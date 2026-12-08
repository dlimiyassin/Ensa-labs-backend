package com.ensa.labs.recherche.bean;

import com.ensa.labs.recherche.bean.enums.ThesisStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "theses")
public class Thesis {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /** Doctoral student ("doctorant"). */
    @Column(nullable = false)
    private String author;

    /** Subject of the thesis ("sujet"). */
    @Column(nullable = false, length = 2000)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ThesisStatus status = ThesisStatus.ONGOING;

    /** Year the student registered for the doctorate. */
    private Integer registrationYear;

    /** Set once the thesis is defended. */
    private LocalDate defenseDate;

    /** Supervisor ("encadrant"). */
    private String supervisor;

    /** Co-supervisor ("co-encadrant"), in addition to the main supervisor. */
    private String coSupervisor;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Thesis that)) return false; return Objects.equals(getId(), that.getId());}    
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
