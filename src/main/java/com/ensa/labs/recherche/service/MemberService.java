package com.ensa.labs.recherche.service;

import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.enums.MemberRoleInLab;
import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.exception.ResourceNotFoundException;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.dao.EquipeRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.recherche.dto.MemberDTO;
import com.ensa.labs.recherche.mapper.MemberMapper;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final LabRepository labRepository;
    private final EquipeRepository equipeRepository;
    private final UserDao userDao;
    private final MemberMapper memberMapper;
    private final AccessControlService accessControlService;
    private final LabStructureSync labStructureSync;

    public MemberService(MemberRepository memberRepository, LabRepository labRepository, EquipeRepository equipeRepository, UserDao userDao, MemberMapper memberMapper, AccessControlService accessControlService, LabStructureSync labStructureSync) {
        this.memberRepository = memberRepository;
        this.labRepository = labRepository;
        this.equipeRepository = equipeRepository;
        this.userDao = userDao;
        this.memberMapper = memberMapper;
        this.accessControlService = accessControlService;
        this.labStructureSync = labStructureSync;
    }

    public List<MemberDTO> findAll() { return memberRepository.findAll().stream().map(memberMapper::toDto).toList(); }

    public MemberDTO findById(String id) { return memberMapper.toDto(get(id)); }

    public List<MemberDTO> findByLabAcronym(String acronym) { return memberRepository.findByLabAcronym(acronym).stream().map(memberMapper::toDto).toList(); }

    @Transactional
    public MemberDTO create(MemberDTO dto) {
        accessControlService.assertCanManageLab(dto.labAcronym());
        Member member = memberMapper.toEntity(dto);
        member.setId(null);
        member.setRoleInLab(MemberRoleInLab.MEMBER);   // a seat is taken through the lab, below
        applyRelations(member, dto);
        Member saved = memberRepository.save(member);
        takeRequestedSeat(saved, dto.roleInLab());
        return memberMapper.toDto(saved);
    }

    @Transactional
    public MemberDTO update(String id, MemberDTO dto) {
        Member member = get(id);
        accessControlService.assertCanManageLab(member.getLab() != null ? member.getLab().getAcronym() : null);
        accessControlService.assertCanManageLab(dto.labAcronym());
        member.setFirstName(dto.firstName());
        member.setLastName(dto.lastName());
        member.setGrade(dto.grade());
        member.setSpeciality(dto.speciality());
        member.setEstablishment(dto.establishment());
        member.setEmail(dto.email() == null || dto.email().isBlank() ? null : dto.email().trim());
        if (dto.associationType() != null) member.setAssociationType(dto.associationType());
        member.setImage(dto.image());
        applyRelations(member, dto);
        Member saved = memberRepository.save(member);
        releaseSeatsNoLongerHeld(saved);
        takeRequestedSeat(saved, dto.roleInLab());
        // A newly linked account of a director / deputy director gets the director role.
        labStructureSync.syncDirectorRoles(List.of());
        labStructureSync.syncRolesInLab();
        return memberMapper.toDto(saved);
    }

    /** Removes the member and every reference to it (lab direction and council, supervised doctoral students, teams). */
    @Transactional
    public void delete(String id) {
        Member member = get(id);
        accessControlService.assertCanManageLab(member.getLab() != null ? member.getLab().getAcronym() : null);
        boolean leadsALab = labRepository.findAll().stream()
                .anyMatch(lab -> member.equals(lab.getDirecteur()) || member.equals(lab.getDirecteurAdjoint()));
        if (leadsALab) accessControlService.assertCanAppointLabDirection();   // deleting them empties the seat
        labRepository.findAll().forEach(lab -> {
            boolean changed = false;
            if (member.equals(lab.getDirecteur())) { lab.setDirecteur(null); changed = true; }
            if (member.equals(lab.getDirecteurAdjoint())) { lab.setDirecteurAdjoint(null); changed = true; }
            if (lab.getConseilEnseignants().remove(member)) changed = true;
            if (member.equals(lab.getRepresentantDoctorants())) { lab.setRepresentantDoctorants(null); changed = true; }
            if (changed) labRepository.save(lab);
        });
        memberRepository.findByEncadrantId(id).forEach(doctorant -> {
            doctorant.setEncadrant(null);
            memberRepository.save(doctorant);
        });
        equipeRepository.findByResponsableId(id).forEach(equipe -> {
            equipe.setResponsable(null);
            equipeRepository.save(equipe);
        });
        equipeRepository.findByMembersId(id).forEach(equipe -> {
            equipe.getMembers().remove(member);
            equipeRepository.save(equipe);
        });
        if (member.getLab() != null) {
            member.getLab().getMembers().remove(member);
        }
        memberRepository.delete(member);
    }

    private void applyRelations(Member member, MemberDTO dto) {
        member.setLab(labRepository.findByAcronym(dto.labAcronym()).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", dto.labAcronym())));
        if (member.getId() != null) {
            equipeRepository.findByResponsableId(member.getId())
                    .forEach(team -> LeadershipEligibility.validate(member, team.getLab()));
        }
        member.setEncadrant(resolveEncadrant(member, dto.encadrantId()));
        // Linking a member to an account changes its authorization scope: only a super admin may change it.
        String currentUserId = member.getUser() != null ? member.getUser().getId() : null;
        String requestedUserId = dto.userId() == null || dto.userId().isBlank() ? null : dto.userId();
        if (!Objects.equals(currentUserId, requestedUserId) && accessControlService.currentScope().isSuperAdmin()) {
            member.setUser(requestedUserId == null ? null : userDao.findById(requestedUserId).orElseThrow(() -> new ResourceNotFoundException("User", "id", requestedUserId)));
        }
        labStructureSync.validateAccountRoles(member.getUser(), member);
    }

    /** Only a doctoral student has a supervisor, and it is a teacher-researcher of the same lab. */
    private Member resolveEncadrant(Member member, String encadrantId) {
        if (member.getAssociationType() != MemberAssociationType.DOCTORANT || encadrantId == null || encadrantId.isBlank()) {
            return null;
        }
        Member encadrant = get(encadrantId);
        boolean sameLab = encadrant.getLab() != null && member.getLab() != null && encadrant.getLab().getId().equals(member.getLab().getId());
        boolean teacher = encadrant.getAssociationType() == MemberAssociationType.PERMANENT || encadrant.getAssociationType() == MemberAssociationType.ASSOCIATED;
        if (!sameLab || !teacher || encadrant.equals(member)) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "The supervisor must be a permanent or associated member of the same lab");
        }
        return encadrant;
    }

    /**
     * A member that is no longer permanent leaves the elected council seats, one that is no longer a
     * doctoral student stops representing them, and a member moved to another lab leaves the council of
     * the previous one.
     */
    private void releaseSeatsNoLongerHeld(Member member) {
        labRepository.findAll().forEach(lab -> {
            boolean ownLab = member.getLab() != null && lab.getId().equals(member.getLab().getId());
            if (LeadershipEligibility.holdsSeat(member, lab)) LeadershipEligibility.validate(member, lab);
            boolean changed = false;
            if ((!ownLab || member.getAssociationType() != MemberAssociationType.PERMANENT) && lab.getConseilEnseignants().remove(member)) {
                changed = true;
            }
            if (member.equals(lab.getRepresentantDoctorants()) && (!ownLab || member.getAssociationType() != MemberAssociationType.DOCTORANT)) {
                lab.setRepresentantDoctorants(null);
                changed = true;
            }
            if (changed) labRepository.save(lab);
        });
    }

    /**
     * "Rôle dans le laboratoire" chosen on the member form: the lab's direction is the single source
     * of truth, so the request is applied to the lab. Naming a member director (or deputy) replaces
     * the previous one, so a lab never has two; choosing "Membre" for the director or deputy leaves
     * that seat empty. The usual rules apply: a permanent member of that lab, director and deputy
     * distinct; someone who takes a seat leaves the elected seats of the council.
     */
    private void takeRequestedSeat(Member member, MemberRoleInLab requested) {
        Lab lab = member.getLab();
        if (requested == null || lab == null) return;
        boolean isDirector = member.equals(lab.getDirecteur());
        boolean isDeputy = member.equals(lab.getDirecteurAdjoint());
        List<Member> formerLeaders = java.util.stream.Stream.of(lab.getDirecteur(), lab.getDirecteurAdjoint())
                .filter(Objects::nonNull).toList();
        boolean changesSeat = switch (requested) {
            case DIRECTEUR -> !isDirector;
            case DIRECTEUR_ADJOINT -> !isDeputy;
            case MEMBER -> isDirector || isDeputy;
        };
        if (changesSeat) accessControlService.assertCanAppointLabDirection();
        switch (requested) {
            case DIRECTEUR -> {
                if (isDirector) return;
                LeadershipEligibility.validate(member, lab);
                if (isDeputy) lab.setDirecteurAdjoint(null);
                lab.getConseilEnseignants().remove(member);
                lab.setDirecteur(member);
            }
            case DIRECTEUR_ADJOINT -> {
                if (isDeputy) return;
                LeadershipEligibility.validate(member, lab);
                if (isDirector) lab.setDirecteur(null);
                lab.getConseilEnseignants().remove(member);
                lab.setDirecteurAdjoint(member);
            }
            case MEMBER -> {
                if (!isDirector && !isDeputy) return;
                if (isDirector) lab.setDirecteur(null);
                if (isDeputy) lab.setDirecteurAdjoint(null);
            }
        }
        labRepository.save(lab);
        labStructureSync.syncDirectorRoles(formerLeaders);
        labStructureSync.syncRolesInLab();
    }

    private Member get(String id) { return memberRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Member", "id", id)); }
}
