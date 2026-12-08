package com.ensa.labs.recherche.bean;

import com.ensa.labs.recherche.bean.enums.FormationLevel;
import com.ensa.labs.recherche.bean.enums.FormationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/** Training run by a lab: continuing education, initial training or workshop. */
@Getter
@Setter
@Entity
@Table(name = "formations")
public class Formation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 500)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FormationType type;

    /** Level ("niveau"): licence, master... */
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private FormationLevel level;

    private String speciality;

    /** Free text, e.g. "2 ans", "3 jours", "40 heures". */
    @Column(length = 100)
    private String duration;

    @Column(length = 4000)
    private String description;

    /** Page with the full programme and registration, e.g. the school's master page. */
    @Column(length = 1000)
    private String link;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (o == null || getClass() != o.getClass()) return false; Formation that = (Formation) o; return Objects.equals(id, that.id);}
    @Override
    public int hashCode() { return Objects.hash(id); }
}
