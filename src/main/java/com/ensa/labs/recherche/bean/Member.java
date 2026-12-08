package com.ensa.labs.recherche.bean;

import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.bean.enums.MemberGrade;
import com.ensa.labs.recherche.bean.enums.MemberRoleInLab;
import com.ensa.labs.zBase.security.bean.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "members")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Enumerated(EnumType.STRING)
    private MemberGrade grade;

    private String speciality;

    private String establishment;

    /** Profile picture path, relative to the upload directory (served by /api/files/get-image). */
    private String image;

    /** Public contact address, shown under the member on the lab page (not the login e-mail). */
    @Column(length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberAssociationType associationType = MemberAssociationType.PERMANENT;

    @Enumerated(EnumType.STRING)
    private MemberRoleInLab roleInLab = MemberRoleInLab.MEMBER;

    /** For a doctoral student: the member who supervises the thesis ("encadrant"). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Member encadrant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Member member)) return false; return Objects.equals(getId(), member.getId());}    
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
