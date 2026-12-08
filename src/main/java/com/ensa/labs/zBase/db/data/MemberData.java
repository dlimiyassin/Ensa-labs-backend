package com.ensa.labs.zBase.db.data;

import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.bean.enums.MemberGrade;
import com.ensa.labs.recherche.bean.enums.MemberRoleInLab;

/**
 * A seeded lab member. Permanent, associated and doctoral members get a login account
 * (username "firstname.lastname", password = CIN); administrative staff do not.
 *
 * @param encadrantFullName for a doctoral student: "First Last" of the supervising member
 */
public record MemberData(
        String firstName,
        String lastName,
        MemberGrade grade,
        String speciality,
        String establishment,
        String email,
        MemberRoleInLab memberRoleInLab,
        MemberAssociationType associationType,
        String encadrantFullName,
        String labAcronym
) {
    public String fullName() {
        return firstName + " " + lastName;
    }

    public boolean hasAccount() {
        return associationType != MemberAssociationType.ADMINISTRATIF;
    }
}
