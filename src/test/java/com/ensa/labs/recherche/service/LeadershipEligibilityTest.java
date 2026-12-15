package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.bean.enums.MemberGrade;
import com.ensa.labs.recherche.dao.EquipeRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.zBase.security.bean.Role;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.constant.Roles;
import com.ensa.labs.zBase.security.dao.facade.RoleDao;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class LeadershipEligibilityTest {
    private final Lab lab = lab("A");
    private final Member professor = professor(lab, "P1");

    @Test
    void acceptsSeparatePermanentProfessorsAndVacancies() {
        LeadershipEligibility.validateDirectors(lab, professor, professor(lab, "P2"));
        LeadershipEligibility.validateDirectors(lab, null, null);
    }

    @Test
    void rejectsCrossLabAppointmentsInEitherSeatAndDuplicateAppointments() {
        Lab other = lab("B");
        assertThatThrownBy(() -> LeadershipEligibility.validateDirectors(other, professor, null))
                .isInstanceOf(GlobalException.class);
        assertThatThrownBy(() -> LeadershipEligibility.validateDirectors(other, null, professor))
                .isInstanceOf(GlobalException.class);
        assertThatThrownBy(() -> LeadershipEligibility.validateDirectors(lab, professor, professor))
                .isInstanceOf(GlobalException.class);
    }

    @Test
    void rejectsNonPermanentAndNonTeachingMembers() {
        for (var type : MemberAssociationType.values()) {
            if (type == MemberAssociationType.PERMANENT) continue;
            professor.setAssociationType(type);
            assertThatThrownBy(() -> LeadershipEligibility.validate(professor, lab)).isInstanceOf(GlobalException.class);
        }
        professor.setAssociationType(MemberAssociationType.PERMANENT);
        professor.setGrade(MemberGrade.DOCTORANT);
        assertThatThrownBy(() -> LeadershipEligibility.validate(professor, lab)).isInstanceOf(GlobalException.class);
        professor.setGrade(MemberGrade.MCA);
        professor.setLab(null);
        assertThatThrownBy(() -> LeadershipEligibility.validate(professor, lab)).isInstanceOf(GlobalException.class);
    }

    @Test
    void invalidStoredAppointmentsNeverGrantPermissionsAndManualGrantsRequireASeat() {
        LabRepository labs = mock(LabRepository.class);
        RoleDao roles = mock(RoleDao.class);
        UserDao users = mock(UserDao.class);
        var sync = new LabStructureSync(labs, mock(EquipeRepository.class), users, roles, mock(com.ensa.labs.recherche.dao.MemberRepository.class));
        User account = new User();
        account.setId("user");
        professor.setUser(account);
        Lab other = lab("B");
        other.setDirecteur(professor);
        Role director = new Role();
        director.setName(Roles.LAB_DIRECTOR);
        when(roles.findByName(Roles.LAB_DIRECTOR)).thenReturn(Optional.of(director));
        when(labs.findAll()).thenReturn(List.of(lab, other));
        sync.syncAll();
        verifyNoInteractions(users);
        account.getRoles().add(director);
        assertThatThrownBy(() -> sync.validateAccountRoles(account, professor)).isInstanceOf(GlobalException.class);
        assertThatThrownBy(() -> sync.validateAccountRoles(account, null)).isInstanceOf(GlobalException.class);
        lab.setDirecteurAdjoint(professor);
        sync.validateAccountRoles(account, professor);
        Role team = new Role();
        team.setName(Roles.TEAM_LEADER);
        account.setRoles(java.util.Set.of(team));
        assertThatThrownBy(() -> sync.validateAccountRoles(account, professor)).isInstanceOf(GlobalException.class);
    }

    private static Member professor(Lab lab, String id) {
        Member member = new Member();
        member.setId(id);
        member.setLab(lab);
        member.setGrade(MemberGrade.MCA);
        member.setAssociationType(MemberAssociationType.PERMANENT);
        return member;
    }

    private static Lab lab(String id) {
        Lab lab = new Lab();
        lab.setId(id);
        return lab;
    }
}
