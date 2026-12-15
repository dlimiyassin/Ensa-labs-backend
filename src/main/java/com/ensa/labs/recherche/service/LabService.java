package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.exception.ResourceAlreadyExistsException;
import com.ensa.labs.exception.ResourceNotFoundException;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.dao.DepartmentRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.recherche.dao.PublicationRepository;
import com.ensa.labs.recherche.dao.TagRepository;
import com.ensa.labs.recherche.dao.ThesisRepository;
import com.ensa.labs.recherche.dto.LabDTO;
import com.ensa.labs.recherche.dto.LabSummaryDTO;
import com.ensa.labs.recherche.mapper.LabMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class LabService {
    private final LabRepository labRepository;
    private final DepartmentRepository departmentRepository;
    private final TagRepository tagRepository;
    private final MemberRepository memberRepository;
    private final PublicationRepository publicationRepository;
    private final ThesisRepository thesisRepository;
    private final LabMapper labMapper;
    private final ThematiqueRechercheService thematiqueRechercheService;
    private final AccessControlService accessControlService;
    private final LabStructureSync labStructureSync;

    public LabService(LabRepository labRepository, DepartmentRepository departmentRepository, TagRepository tagRepository,
                      MemberRepository memberRepository, PublicationRepository publicationRepository, ThesisRepository thesisRepository,
                      LabMapper labMapper, ThematiqueRechercheService thematiqueRechercheService,
                      AccessControlService accessControlService, LabStructureSync labStructureSync) {
        this.labRepository = labRepository;
        this.departmentRepository = departmentRepository;
        this.tagRepository = tagRepository;
        this.memberRepository = memberRepository;
        this.publicationRepository = publicationRepository;
        this.thesisRepository = thesisRepository;
        this.labMapper = labMapper;
        this.thematiqueRechercheService = thematiqueRechercheService;
        this.accessControlService = accessControlService;
        this.labStructureSync = labStructureSync;
    }

    public List<LabDTO> findAll() { return labRepository.findAll().stream().map(labMapper::toDto).toList(); }

    /** Menus and home page: acronym, names and counts only, sorted by acronym. */
    @Transactional(readOnly = true)
    public List<LabSummaryDTO> findSummaries() {
        return labRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(Lab::getAcronym, String.CASE_INSENSITIVE_ORDER))
                .map(lab -> new LabSummaryDTO(
                        lab.getId(),
                        lab.getAcronym(),
                        lab.getTitleFr(),
                        lab.getTitleEn(),
                        lab.getShortTitle(),
                        lab.getUniversity(),
                        lab.getProgram(),
                        (int) memberRepository.countByLabId(lab.getId()),
                        lab.getAxesRecherche().stream()
                                .map(axe -> axe.getTitle())
                                .filter(title -> title != null && !title.isBlank())
                                .map(String::trim)
                                .distinct()
                                .sorted()
                                .toList()))
                .toList();
    }

    public LabDTO findById(String id) { return labMapper.toDto(get(id)); }

    public LabDTO findByAcronym(String acronym) { return labMapper.toDto(getByAcronym(acronym)); }

    public List<LabDTO> findByEstablishment(String establishment) { return labRepository.findByEstablishmentIgnoreCase(establishment).stream().map(labMapper::toDto).toList(); }

    public List<LabDTO> findByDepartmentName(String departmentName) { return labRepository.findByDepartmentNameIgnoreCase(departmentName).stream().map(labMapper::toDto).toList(); }

    @Transactional
    public LabDTO create(LabDTO dto) {
        assertAcronymAvailable(dto.acronym(), null);
        Lab lab = labMapper.toEntity(dto);
        lab.setId(null);
        applyRelations(lab, dto);
        Lab saved = labRepository.save(lab);
        labStructureSync.syncDirectorRoles(List.of());
        labStructureSync.syncRolesInLab();
        return labMapper.toDto(saved);
    }

    @Transactional
    public LabDTO update(String id, LabDTO dto) {
        Lab lab = get(id);
        accessControlService.assertCanManageLab(lab.getAcronym());
        assertAcronymAvailable(dto.acronym(), id);
        lab.setTitleFr(dto.titleFr());
        lab.setTitleEn(dto.titleEn());
        lab.setShortTitle(dto.shortTitle() == null || dto.shortTitle().isBlank() ? null : dto.shortTitle().trim());
        lab.setAcronym(dto.acronym());
        lab.setUniversity(dto.university());
        lab.setProgram(dto.program());
        lab.setAccreditationStart(dto.accreditationStart());
        lab.setAccreditationEnd(dto.accreditationEnd());
        lab.setEstablishment(dto.establishment());
        lab.setEmail(dto.email());
        lab.setDescription(dto.description() == null || dto.description().isBlank() ? null : dto.description().trim());
        lab.setSocialLinks(labMapper.toSocialLinks(dto.socialLinks()));
        List<Member> formerLeaders = java.util.Arrays.asList(lab.getDirecteur(), lab.getDirecteurAdjoint());
        applyRelations(lab, dto);
        Lab saved = labRepository.save(lab);
        labStructureSync.syncDirectorRoles(formerLeaders);
        labStructureSync.syncRolesInLab();
        return labMapper.toDto(saved);
    }

    /** Only empty labs can be deleted: members, teams and scientific records must be moved or removed first. */
    @Transactional
    public void delete(String id) {
        Lab lab = get(id);
        List<String> blockers = new ArrayList<>();
        if (!lab.getMembers().isEmpty()) blockers.add(lab.getMembers().size() + " member(s)");
        if (!lab.getEquipes().isEmpty()) blockers.add(lab.getEquipes().size() + " team(s)");
        int publications = publicationRepository.findByLabAcronym(lab.getAcronym()).size();
        if (publications > 0) blockers.add(publications + " publication(s)");
        int theses = thesisRepository.findByLabAcronym(lab.getAcronym()).size();
        if (theses > 0) blockers.add(theses + " thesis/theses");
        if (!lab.getCollaborations().isEmpty()) blockers.add(lab.getCollaborations().size() + " collaboration(s)");
        if (!lab.getEquipments().isEmpty()) blockers.add(lab.getEquipments().size() + " equipment(s)");
        if (!lab.getCompetences().isEmpty()) blockers.add(lab.getCompetences().size() + " competence(s)");
        if (!lab.getAxesRecherche().isEmpty()) blockers.add(lab.getAxesRecherche().size() + " research axis/axes");
        if (!blockers.isEmpty()) {
            throw new GlobalException(HttpStatus.CONFLICT, "Lab " + lab.getAcronym() + " is not empty: " + String.join(", ", blockers));
        }
        lab.getDomainesRecherche().forEach(d -> d.getLabs().remove(lab));
        lab.getDomainesRecherche().clear();
        lab.getTags().clear();
        labRepository.delete(lab);
    }

    private void applyRelations(Lab lab, LabDTO dto) {
        if (dto.department() != null && dto.department().id() != null) {
            lab.setDepartment(departmentRepository.findById(dto.department().id()).orElseThrow(() -> new ResourceNotFoundException("Department", "id", dto.department().id())));
        }
        if (dto.thematiquesRecherche() != null) {
            lab.getDomainesRecherche().forEach(d -> d.getLabs().remove(lab));
            var thematiques = new HashSet<>(dto.thematiquesRecherche().stream()
                    .map(thematiqueRechercheService::resolve)
                    .toList());
            thematiques.forEach(d -> d.getLabs().add(lab));
            lab.setDomainesRecherche(thematiques);
        }
        if (dto.tags() != null) {
            lab.setTags(new HashSet<>(dto.tags().stream()
                    .filter(t -> t.id() != null)
                    .map(t -> tagRepository.findById(t.id()).orElseThrow(() -> new ResourceNotFoundException("Tag", "id", t.id())))
                    .toList()));
        }
        Member director = findMember(dto.directeur() == null ? null : dto.directeur().id());
        Member deputy = findMember(dto.directeurAdjoint() == null ? null : dto.directeurAdjoint().id());
        if (!java.util.Objects.equals(director, lab.getDirecteur()) || !java.util.Objects.equals(deputy, lab.getDirecteurAdjoint())) {
            accessControlService.assertCanAppointLabDirection();
        }
        LeadershipEligibility.validateDirectors(lab, director, deputy);
        lab.setDirecteur(director);
        lab.setDirecteurAdjoint(deputy);
        applyConseil(lab, dto);
    }

    /**
     * Conseil du laboratoire: besides the director and the deputy, two permanent teacher-researchers
     * of the lab elected by their peers, and one doctoral student of the lab elected by the others.
     */
    private void applyConseil(Lab lab, LabDTO dto) {
        if (dto.conseilEnseignants() != null) {
            List<Member> elected = dto.conseilEnseignants().stream()
                    .filter(m -> m != null && m.id() != null && !m.id().isBlank())
                    .map(m -> findMember(m.id()))
                    .distinct()
                    .toList();
            if (elected.size() > 2) {
                throw new GlobalException(HttpStatus.BAD_REQUEST, "The lab council has two elected teacher-researchers");
            }
            for (Member member : elected) {
                if (!belongsTo(member, lab) || member.getAssociationType() != MemberAssociationType.PERMANENT) {
                    throw new GlobalException(HttpStatus.BAD_REQUEST, "An elected teacher-researcher must be a permanent member of the lab");
                }
                if (member.equals(lab.getDirecteur()) || member.equals(lab.getDirecteurAdjoint())) {
                    throw new GlobalException(HttpStatus.BAD_REQUEST, "The director and the deputy already sit on the council");
                }
            }
            lab.setConseilEnseignants(new ArrayList<>(elected));
        }
        Member representant = findMember(dto.representantDoctorants() == null ? null : dto.representantDoctorants().id());
        if (representant != null && (!belongsTo(representant, lab) || representant.getAssociationType() != MemberAssociationType.DOCTORANT)) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "The doctoral students' representative must be a doctoral student of the lab");
        }
        lab.setRepresentantDoctorants(representant);
    }

    private static boolean belongsTo(Member member, Lab lab) {
        return member.getLab() != null && lab.getId() != null && lab.getId().equals(member.getLab().getId());
    }

    private Member findMember(String id) {
        if (id == null || id.isBlank()) return null;
        return memberRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Member", "id", id));
    }

    private void assertAcronymAvailable(String acronym, String currentId) {
        labRepository.findByAcronym(acronym)
                .filter(other -> !other.getId().equals(currentId))
                .ifPresent(other -> {
                    throw new ResourceAlreadyExistsException("Lab", "acronym", acronym);
                });
    }

    private Lab get(String id) { return labRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Lab", "id", id)); }

    private Lab getByAcronym(String acronym) { return labRepository.findByAcronym(acronym).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", acronym)); }
}
