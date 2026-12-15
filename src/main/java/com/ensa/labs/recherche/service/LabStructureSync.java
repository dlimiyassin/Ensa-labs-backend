package com.ensa.labs.recherche.service;

import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.recherche.bean.enums.MemberRoleInLab;
import com.ensa.labs.recherche.dao.EquipeRepository;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.zBase.security.bean.Role;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.constant.Roles;
import com.ensa.labs.zBase.security.dao.facade.RoleDao;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Keeps what the lab structure says in line with what it grants:
 * the director and the deputy director of a lab both get ROLE_LAB_DIRECTOR.
 */
@Service
public class LabStructureSync {

    private final LabRepository labRepository;
    private final EquipeRepository equipeRepository;
    private final UserDao userDao;
    private final RoleDao roleDao;
    private final MemberRepository memberRepository;

    public LabStructureSync(LabRepository labRepository, EquipeRepository equipeRepository, UserDao userDao, RoleDao roleDao,
                            MemberRepository memberRepository) {
        this.equipeRepository = equipeRepository;
        this.labRepository = labRepository;
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.memberRepository = memberRepository;
    }

    /** Startup pass over data saved before this sync existed: directors and deputies get their role. */
    @Transactional
    public void syncAll() {
        syncDirectorRoles(List.of());
        syncRolesInLab();
    }

    /**
     * The lab decides who leads it (its director and deputy fields); a member's role in the lab only
     * mirrors that, so it can never name a second director or a former deputy.
     */
    @Transactional
    public void syncRolesInLab() {
        for (Member member : memberRepository.findAll()) {
            Lab lab = member.getLab();
            MemberRoleInLab expected = lab == null ? MemberRoleInLab.MEMBER
                    : member.equals(lab.getDirecteur()) ? MemberRoleInLab.DIRECTEUR
                    : member.equals(lab.getDirecteurAdjoint()) ? MemberRoleInLab.DIRECTEUR_ADJOINT
                    : MemberRoleInLab.MEMBER;
            if (member.getRoleInLab() != expected) {
                member.setRoleInLab(expected);
                memberRepository.save(member);
            }
        }
    }

    /**
     * Grants ROLE_LAB_DIRECTOR to the director and deputy director of every lab, and takes it back
     * from the given former director / deputy members when they no longer lead any lab.
     */
    @Transactional
    public void syncDirectorRoles(Collection<Member> formerLeaders) {
        Role role = roleDao.findByName(Roles.LAB_DIRECTOR).orElse(null);
        if (role == null) {
            return;
        }
        Set<String> leaderUserIds = new HashSet<>();
        for (Lab lab : labRepository.findAll()) {
            for (Member leader : Arrays.asList(lab.getDirecteur(), lab.getDirecteurAdjoint())) {
                if (LeadershipEligibility.eligible(leader, lab) && leader.getUser() != null) {
                    leaderUserIds.add(leader.getUser().getId());
                    grant(leader.getUser(), role);
                }
            }
        }
        for (Member former : formerLeaders) {
            if (former != null && former.getUser() != null && !leaderUserIds.contains(former.getUser().getId())) {
                revoke(former.getUser(), role);
            }
        }
    }

    /** Manual role grants and changes of the linked member must agree with the actual appointment. */
    void validateAccountRoles(User user, Member member) {
        if (user == null) return;
        Lab lab = member == null ? null : member.getLab();
        for (Role role : user.getRoles()) {
            if (Roles.LAB_DIRECTOR.equals(role.getName()) &&
                    (!LeadershipEligibility.eligible(member, lab) || !LeadershipEligibility.holdsSeat(member, lab))) {
                throw new GlobalException(HttpStatus.BAD_REQUEST, "Le compte doit être lié au directeur ou à son adjoint.");
            }
            if (Roles.TEAM_LEADER.equals(role.getName()) &&
                    (!LeadershipEligibility.eligible(member, lab) || member.getId() == null
                            || equipeRepository.findByResponsableId(member.getId()).stream()
                            .noneMatch(team -> LeadershipEligibility.eligible(member, team.getLab())))) {
                throw new GlobalException(HttpStatus.BAD_REQUEST, "Le compte doit être lié à un responsable d’équipe du laboratoire.");
            }
        }
    }

    private void grant(User user, Role role) {
        if (user.getRoles().stream().noneMatch(r -> role.getName().equals(r.getName()))) {
            Set<Role> updated = new HashSet<>(user.getRoles());
            updated.add(role);
            user.setRoles(updated);
            userDao.save(user);
        }
    }

    private void revoke(User user, Role role) {
        Set<Role> updated = new HashSet<>(user.getRoles());
        if (updated.removeIf(r -> role.getName().equals(r.getName()))) {
            user.setRoles(updated);
            userDao.save(user);
        }
    }
}
