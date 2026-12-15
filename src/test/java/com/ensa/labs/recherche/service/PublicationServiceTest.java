package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.recherche.bean.Equipe;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.bean.enums.PublicationStatus;
import com.ensa.labs.recherche.bean.enums.PublicationType;
import com.ensa.labs.recherche.dto.PublicationDTO;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.constant.Roles;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class PublicationServiceTest {
    @Autowired PublicationService service;
    @Autowired EntityManager em;
    @Autowired Validator validator;

    private Member owner;
    private Member collaborator;
    private Member unrelated;
    private PublicationType type = PublicationType.ARTICLE;
    private Integer year = 2025;
    private String doi = "https://doi.org/10.1234/Sample";
    private String support = "Test support";
    private String pageEnd = "S15";
    private List<String> names = List.of("External Author", "Ada Example", "Jo Example");
    private List<String> ids;
    private String team;

    @BeforeEach
    void setup() {
        Lab local = lab("TEST-PUB-A");
        owner = member(local, "Ada");
        unrelated = member(local, "Jo");
        collaborator = member(lab("TEST-PUB-B"), "Jo");
        ids = Arrays.asList(null, owner.getId(), collaborator.getId());
        signIn(owner, Roles.RESEARCHER);
    }

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @EnumSource(PublicationType.class)
    void persistsOrderedAuthorsAndLimitsPrivateResults(PublicationType publicationType) {
        type = publicationType;
        PublicationDTO dto = submission();
        assertThat(validator.validate(dto)).isEmpty();
        var saved = service.create(dto);
        assertThat(saved.status()).isEqualTo(PublicationStatus.PENDING);
        em.flush();
        em.clear();
        assertThat(service.findForManagement()).singleElement().satisfies(item -> {
            assertThat(item.authors()).containsExactlyElementsOf(names);
            assertThat(item.authorMemberIds()).containsExactlyElementsOf(ids);
        });
        signIn(collaborator, Roles.DOCTORANT);
        assertThat(service.findForManagement()).extracting(PublicationDTO::id).containsExactly(saved.id());
        signIn(unrelated, Roles.RESEARCHER);
        assertThat(service.findForManagement()).isEmpty();
        assertThat(service.findDuplicates(doi, null, null, null)).isEmpty();
        signIn(owner, Roles.LAB_DIRECTOR);
        service.validate(saved.id(), null);
        assertThat(service.findById(saved.id()).authorMemberIds()).isNull();
        signIn(unrelated, Roles.DOCTORANT);
        assertThat(service.findForManagement()).isEmpty();
        signIn(collaborator, Roles.RESEARCHER);
        assertThat(service.findDuplicates(doi, null, null, null)).hasSize(1);
        assertThatThrownBy(() -> service.update(saved.id(), dto)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void updateExcludesSelfAndRemovesFormerCollaborators() {
        String id = service.create(submission()).id();
        doi = "doi:10.1234/sample";
        names = List.of("Ada Example", "Jo Example");
        ids = Arrays.asList(owner.getId(), null);
        service.update(id, submission());
        em.flush();
        em.clear();
        signIn(collaborator, Roles.RESEARCHER);
        assertThat(service.findForManagement()).isEmpty();
        signIn(unrelated, Roles.RESEARCHER);
        assertThatThrownBy(() -> service.create(submission())).isInstanceOfSatisfying(GlobalException.class,
                ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void validatesRequiredFieldsAndAuthorLinks() {
        year = null;
        names = List.of(" ");
        assertThat(validator.validate(submission())).extracting(v -> v.getPropertyPath().toString())
                .contains("publicationYear", "authors[0].<list element>");
        year = 2025;
        names = List.of("Jo Example");
        ids = List.of(collaborator.getId());
        badRequest();
        ids = List.of(owner.getId());
        badRequest();
        ids = List.of("unknown");
        badRequest();
    }

    @Test
    void validatesDoiPagesSupportAndTeam() {
        doi = "10.123/invalid";
        badRequest();
        doi = null;
        pageEnd = "S2";
        badRequest();
        pageEnd = null;
        support = " ";
        badRequest();
        type = PublicationType.CHAPTER_CONFERENCE;
        badRequest();
        type = PublicationType.BOOK;
        assertThat(service.create(submission()).doi()).isNull();
        Equipe other = new Equipe();
        other.setLab(collaborator.getLab());
        other.setName("Other team");
        em.persist(other);
        team = other.getId();
        badRequest();
    }

    private void badRequest() {
        assertThatThrownBy(() -> service.create(submission())).isInstanceOfSatisfying(GlobalException.class,
                ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    private PublicationDTO submission() {
        return new PublicationDTO(null, "Sample publication", type, year, names, ids, support, null, null,
                null, null, null, support, "S12", pageEnd, doi, "TEST-PUB-A", team,
                null, null, null, null, null, null, null, null);
    }

    private Lab lab(String acronym) {
        Lab lab = new Lab();
        lab.setAcronym(acronym);
        lab.setTitleFr(acronym);
        lab.setTitleEn(acronym);
        em.persist(lab);
        return lab;
    }

    private Member member(Lab lab, String name) {
        User user = new User(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        em.persist(user);
        Member member = new Member();
        member.setUser(user);
        member.setLab(lab);
        member.setFirstName(name);
        member.setLastName("Example");
        em.persist(member);
        return member;
    }

    private void signIn(Member member, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                member.getUser().getUsername(), null, List.of(new SimpleGrantedAuthority(role))));
    }
}
