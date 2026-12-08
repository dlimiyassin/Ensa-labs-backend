package com.ensa.labs.recherche.bean;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "departments")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "department")
    private Set<Lab> labs = new HashSet<>();

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Department that)) return false; return Objects.equals(getId(), that.getId());}    
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
