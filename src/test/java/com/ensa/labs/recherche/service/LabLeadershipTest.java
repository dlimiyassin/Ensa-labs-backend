package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.bean.enums.MemberRoleInLab;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.recherche.dto.MemberDTO;
import com.ensa.labs.recherche.mapper.MemberMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The lab's director and deputy are the single source of truth; the role chosen on the member form is
 * applied to the lab. Runs on the local data, rolled back after each test.
 */
@SpringBootTest
@Transactional
class LabLeadershipTest {
    @Autowired private MemberService memberService;
    @Autowired private MemberMapper memberMapper;
    @Autowired private MemberRepository memberRepository;
    @Autowired private LabRepository labRepository;

    @BeforeEach
    void signInAsSuperAdmin() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "y.dlimi", null, List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"))));
    }

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    private Lab lab() {
        return labRepository.findByAcronym("LaRESI").orElseThrow();
    }

    /** A permanent member of the lab who holds no seat. */
    private Member ordinaryPermanent(Lab lab, Member... except) {
        return memberRepository.findByLabAcronym(lab.getAcronym()).stream()
                .filter(m -> m.getAssociationType() == MemberAssociationType.PERMANENT)
                .filter(m -> !m.equals(lab.getDirecteur()) && !m.equals(lab.getDirecteurAdjoint()))
                .filter(m -> List.of(except).stream().noneMatch(m::equals))
                .findFirst().orElseThrow();
    }

    private void setRole(Member member, MemberRoleInLab role) {
        MemberDTO d = memberMapper.toDto(member);
        memberService.update(member.getId(), new MemberDTO(d.id(), d.firstName(), d.lastName(), d.grade(), d.speciality(),
                d.establishment(), d.email(), d.associationType(), role, d.encadrantId(), d.encadrantName(),
                d.doctorants(), d.labAcronym(), d.userId(), d.image()));
    }

    private long countWithRole(Lab lab, MemberRoleInLab role) {
        return memberRepository.findByLabAcronym(lab.getAcronym()).stream().filter(m -> m.getRoleInLab() == role).count();
    }

    @Test
    void namingADirectorOnTheMemberFormReplacesTheFormerOne() {
        Lab lab = lab();
        Member former = lab.getDirecteur();
        Member candidate = ordinaryPermanent(lab);

        setRole(candidate, MemberRoleInLab.DIRECTEUR);

        assertThat(lab().getDirecteur()).isEqualTo(candidate);
        assertThat(memberRepository.findById(former.getId()).orElseThrow().getRoleInLab()).isEqualTo(MemberRoleInLab.MEMBER);
        assertThat(countWithRole(lab(), MemberRoleInLab.DIRECTEUR)).as("never two directors").isOne();
    }

    @Test
    void namingADeputyOnTheMemberFormUpdatesTheLab() {
        Lab lab = lab();
        Member former = lab.getDirecteurAdjoint();
        Member candidate = ordinaryPermanent(lab);

        setRole(candidate, MemberRoleInLab.DIRECTEUR_ADJOINT);

        assertThat(lab().getDirecteurAdjoint()).as("what the public page shows").isEqualTo(candidate);
        assertThat(lab().getConseilEnseignants()).doesNotContain(candidate);
        assertThat(memberRepository.findById(former.getId()).orElseThrow().getRoleInLab()).isEqualTo(MemberRoleInLab.MEMBER);
        assertThat(countWithRole(lab(), MemberRoleInLab.DIRECTEUR_ADJOINT)).isOne();
    }

    @Test
    void aDoctoralStudentCannotBecomeDirector() {
        Lab lab = lab();
        Member doctorant = memberRepository.findByLabAcronym(lab.getAcronym()).stream()
                .filter(m -> m.getAssociationType() == MemberAssociationType.DOCTORANT).findFirst().orElseThrow();
        Member director = lab.getDirecteur();

        assertThatThrownBy(() -> setRole(doctorant, MemberRoleInLab.DIRECTEUR)).isInstanceOf(GlobalException.class);
        assertThat(lab().getDirecteur()).isEqualTo(director);
    }

    @Test
    void choosingMemberForTheDeputyLeavesTheSeatEmpty() {
        Lab lab = lab();
        Member deputy = lab.getDirecteurAdjoint();

        setRole(deputy, MemberRoleInLab.MEMBER);

        assertThat(lab().getDirecteurAdjoint()).isNull();
        assertThat(countWithRole(lab(), MemberRoleInLab.DIRECTEUR_ADJOINT)).isZero();
    }

    private void signInAsLaresiDirector() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "r.allaoui", null, List.of(new SimpleGrantedAuthority("ROLE_LAB_DIRECTOR"),
                new SimpleGrantedAuthority("ROLE_RESEARCHER"))));
    }

    @Test
    void aLabDirectorCannotAppointTheDirectionButStillManagesMembers() {
        Lab lab = lab();
        Member director = lab.getDirecteur();
        Member deputy = lab.getDirecteurAdjoint();
        Member candidate = ordinaryPermanent(lab);
        signInAsLaresiDirector();

        assertThatThrownBy(() -> setRole(candidate, MemberRoleInLab.DIRECTEUR_ADJOINT)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> setRole(candidate, MemberRoleInLab.DIRECTEUR)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> setRole(deputy, MemberRoleInLab.MEMBER)).as("nor remove the deputy").isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> memberService.delete(deputy.getId())).as("nor delete the deputy").isInstanceOf(AccessDeniedException.class);
        assertThat(lab().getDirecteur()).isEqualTo(director);
        assertThat(lab().getDirecteurAdjoint()).isEqualTo(deputy);

        setRole(candidate, MemberRoleInLab.MEMBER);   // an ordinary edit of a member of her lab still works
    }
}
