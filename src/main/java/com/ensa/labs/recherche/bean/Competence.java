package com.ensa.labs.recherche.bean;

import com.ensa.labs.recherche.bean.enums.CompetenceType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "competences")
public class Competence {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 1500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompetenceType type;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Competence that)) return false; return Objects.equals(getId(), that.getId());}    
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
