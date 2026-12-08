package com.ensa.labs.recherche.bean;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "equipes")
public class Equipe {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @OneToMany(mappedBy = "equipe")
    private Set<AxeRecherche> axesRecherche = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "equipe_members", joinColumns = @JoinColumn(name = "equipe_id"), inverseJoinColumns = @JoinColumn(name = "member_id"))
    @OrderBy("lastName ASC, firstName ASC")
    private Set<Member> members = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Member responsable;

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Equipe equipe)) return false; return Objects.equals(getId(), equipe.getId());}
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
