package com.ensa.labs.recherche.bean;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "axes_recherche")
public class AxeRecherche {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 1000)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof AxeRecherche that)) return false; return Objects.equals(getId(), that.getId());}
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
