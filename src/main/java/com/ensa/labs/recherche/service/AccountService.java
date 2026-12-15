package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.recherche.bean.Publication;
import com.ensa.labs.recherche.bean.Thesis;
import com.ensa.labs.recherche.bean.enums.ThesisStatus;
import com.ensa.labs.recherche.dao.FormationRepository;
import com.ensa.labs.recherche.dao.ScientificEventRepository;
import com.ensa.labs.recherche.bean.enums.PublicationStatus;
import com.ensa.labs.recherche.bean.enums.PublicationType;
import com.ensa.labs.recherche.dao.CollaborationRepository;
import com.ensa.labs.recherche.dao.CompetenceRepository;
import com.ensa.labs.recherche.dao.EquipeRepository;
import com.ensa.labs.recherche.dao.EquipmentRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.recherche.dao.PublicationRepository;
import com.ensa.labs.recherche.dao.ThesisRepository;
import com.ensa.labs.recherche.dto.CurrentUserDTO;
import com.ensa.labs.recherche.dto.DashboardStatsDTO;
import com.ensa.labs.recherche.dto.PasswordChangeDTO;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.service.facade.AuthService;
import com.ensa.labs.zBase.security.ws.dto.JWTAuthResponse;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Endpoints about the authenticated account itself (profile, password, dashboard counters). */
@Service
public class AccountService {
    private final AccessControlService accessControlService;
    private final AuthService authService;
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final LabRepository labRepository;
    private final MemberRepository memberRepository;
    private final EquipeRepository equipeRepository;
    private final PublicationRepository publicationRepository;
    private final ThesisRepository thesisRepository;
    private final ScientificEventRepository eventRepository;
    private final FormationRepository formationRepository;
    private final CollaborationRepository collaborationRepository;
    private final EquipmentRepository equipmentRepository;
    private final CompetenceRepository competenceRepository;

    public AccountService(AccessControlService accessControlService, UserDao userDao, PasswordEncoder passwordEncoder,
                          LabRepository labRepository, MemberRepository memberRepository, EquipeRepository equipeRepository,
                          PublicationRepository publicationRepository, ThesisRepository thesisRepository,
                          ScientificEventRepository eventRepository, FormationRepository formationRepository,
                          CollaborationRepository collaborationRepository, EquipmentRepository equipmentRepository,
                          CompetenceRepository competenceRepository, AuthService authService) {
        this.accessControlService = accessControlService;
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.labRepository = labRepository;
        this.memberRepository = memberRepository;
        this.equipeRepository = equipeRepository;
        this.publicationRepository = publicationRepository;
        this.thesisRepository = thesisRepository;
        this.eventRepository = eventRepository;
        this.formationRepository = formationRepository;
        this.collaborationRepository = collaborationRepository;
        this.equipmentRepository = equipmentRepository;
        this.competenceRepository = competenceRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public CurrentUserDTO me() {
        AccessControlService.Scope scope = accessControlService.currentScope();
        User user = scope.user();
        if (user == null) {
            throw new GlobalException(HttpStatus.UNAUTHORIZED, "Unknown account");
        }
        return new CurrentUserDTO(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                scope.roles().stream().sorted().toList(),
                scope.member() != null ? scope.member().getId() : null,
                scope.labAcronym(),
                scope.ledEquipeIds().stream().sorted().toList(),
                scope.member() != null ? scope.member().getImage() : null);
    }

    /**
     * Replaces the password and ends the "must change password" state. The refresh tokens issued so
     * far stop working (token version), so new tokens are returned for this session.
     */
    @Transactional
    public JWTAuthResponse changePassword(PasswordChangeDTO dto) {
        User user = accessControlService.currentUser()
                .orElseThrow(() -> new GlobalException(HttpStatus.UNAUTHORIZED, "Unknown account"));
        if (!passwordEncoder.matches(dto.currentPassword(), user.getPassword())) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        if (dto.newPassword().equals(dto.currentPassword())) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "Le nouveau mot de passe doit être différent de l'actuel.");
        }
        if (user.getCin() != null && dto.newPassword().trim().equalsIgnoreCase(user.getCin().trim())) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "Le mot de passe ne peut pas être votre CIN.");
        }
        user.setPassword(passwordEncoder.encode(dto.newPassword()));
        user.setMustChangePassword(false);
        User saved = userDao.save(user);
        return authService.issueTokens(saved, saved.getRoles().stream().map(role -> role.getName()).toList());
    }

    /** Global counters for a super admin, lab counters for everybody else (or for the requested lab). */
    @Transactional(readOnly = true)
    public DashboardStatsDTO stats(String requestedLab) {
        AccessControlService.Scope scope = accessControlService.currentScope();
        String lab = requestedLab != null && !requestedLab.isBlank() ? requestedLab
                : scope.isSuperAdmin() ? null : scope.labAcronym();
        long pendingReviews = publicationRepository.findAll().stream()
                .filter(p -> p.getStatus() == PublicationStatus.PENDING)
                .filter(p -> accessControlService.canReviewPublication(scope,
                        p.getLab() != null ? p.getLab().getAcronym() : null,
                        p.getEquipe() != null ? p.getEquipe().getId() : null))
                .count();
        List<Publication> publications = (lab == null ? publicationRepository.findAll() : publicationRepository.findByLabAcronym(lab))
                .stream().filter(Publication::isPublic).toList();
        List<Thesis> theses = lab == null ? thesisRepository.findAll() : thesisRepository.findByLabAcronym(lab);
        return new DashboardStatsDTO(lab,
                lab == null ? labRepository.count() : labRepository.findByAcronym(lab).isPresent() ? 1 : 0,
                lab == null ? memberRepository.count() : memberRepository.findByLabAcronym(lab).size(),
                lab == null ? equipeRepository.count() : equipeRepository.findByLabAcronym(lab).size(),
                count(publications, PublicationType.ARTICLE),
                count(publications, PublicationType.BOOK),
                count(publications, PublicationType.CHAPTER_CONFERENCE),
                theses.stream().filter(t -> t.getStatus() == ThesisStatus.ONGOING).count(),
                theses.stream().filter(t -> t.getStatus() == ThesisStatus.DEFENDED).count(),
                lab == null ? eventRepository.count() : eventRepository.findByLabAcronymOrderByStartDateDesc(lab).size(),
                lab == null ? formationRepository.count() : formationRepository.findByLabAcronymOrderByTitleAsc(lab).size(),
                lab == null ? collaborationRepository.count() : collaborationRepository.findByLabAcronym(lab).size(),
                lab == null ? equipmentRepository.count() : equipmentRepository.findByLabAcronym(lab).size(),
                lab == null ? competenceRepository.count() : competenceRepository.findByLabAcronym(lab).size(),
                pendingReviews);
    }

    private static long count(List<Publication> publications, PublicationType type) {
        return publications.stream().filter(p -> p.getType() == type).count();
    }
}
