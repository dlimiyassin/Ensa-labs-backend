package com.ensa.labs.recherche.bean;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "labs")
public class Lab {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String titleFr;

    @Column(nullable = false)
    private String titleEn;

    /** Short name for menus ("Ingénierie et Innovation"); the full French title is used elsewhere. */
    @Column(length = 80)
    private String shortTitle;

    @Column(nullable = false, unique = true)
    private String acronym;

    private String university;
    private String program;
    private LocalDate accreditationStart;
    private LocalDate accreditationEnd;
    private String establishment;
    private String email;

    /** Presentation paragraph shown in the "À propos" section of the public lab page. */
    @Column(length = 4000)
    private String description;

    @Embedded
    private SocialLinks socialLinks = new SocialLinks();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "directeur_id")
    private Member directeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "directeur_adjoint_id")
    private Member directeurAdjoint;

    /** Alphabetical, so lists show members in a stable order. */
    @OneToMany(mappedBy = "lab")
    @OrderBy("lastName ASC, firstName ASC")
    private Set<Member> members = new LinkedHashSet<>();

    // Thématiques de recherche
    @ManyToMany
    @JoinTable(name = "lab_domaines_recherche", joinColumns = @JoinColumn(name = "lab_id"), inverseJoinColumns = @JoinColumn(name = "domaine_recherche_id"))
    private Set<DomaineRecherche> domainesRecherche = new HashSet<>();

    // Axes de recherche
    @OneToMany(mappedBy = "lab")
    private Set<AxeRecherche> axesRecherche = new HashSet<>();

    @OneToMany(mappedBy = "lab")
    private Set<Equipment> equipments = new HashSet<>();

    @OneToMany(mappedBy = "lab")
    private Set<Competence> competences = new HashSet<>();

    // Conseil du laboratoire: director and deputy (above), two permanent teacher-researchers
    // elected by their peers, and one representative of the doctoral students.
    @ManyToMany
    @OrderColumn(name = "seat")
    @JoinTable(name = "lab_conseil_enseignants", joinColumns = @JoinColumn(name = "lab_id"), inverseJoinColumns = @JoinColumn(name = "member_id"))
    private List<Member> conseilEnseignants = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "representant_doctorants_id")
    private Member representantDoctorants;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToMany(mappedBy = "lab")
    private Set<Equipe> equipes = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "lab_tags", joinColumns = @JoinColumn(name = "lab_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

    @OneToMany(mappedBy = "lab")
    private Set<Collaboration> collaborations = new HashSet<>();

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Lab lab)) return false; return Objects.equals(getId(), lab.getId());}    
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
