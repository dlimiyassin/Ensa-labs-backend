package com.ensa.labs.recherche.bean;

import com.ensa.labs.recherche.bean.enums.ScientificEventType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Objects;

/** Scientific event organised by a lab: conference, seminar, workshop, study day. */
@Getter
@Setter
@Entity
@Table(name = "scientific_events")
public class ScientificEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 500)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ScientificEventType type;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    private String location;

    @Column(length = 1000)
    private String organizers;

    @Column(length = 1000)
    private String link;

    @Column(length = 4000)
    private String description;

    /** Poster or picture path, relative to the upload directory. */
    private String image;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (o == null || getClass() != o.getClass()) return false; ScientificEvent that = (ScientificEvent) o; return Objects.equals(id, that.id);}
    @Override
    public int hashCode() { return Objects.hash(id); }
}
