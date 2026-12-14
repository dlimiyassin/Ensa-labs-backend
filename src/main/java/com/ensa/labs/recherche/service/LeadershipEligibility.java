package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.bean.enums.MemberGrade;
import org.springframework.http.HttpStatus;

import java.util.Set;

public final class LeadershipEligibility {
    private static final Set<MemberGrade> TEACHING_GRADES = Set.of(
            MemberGrade.PES, MemberGrade.MCA, MemberGrade.MCH, MemberGrade.PA);

    private LeadershipEligibility() {}

    public static boolean eligible(Member member, Lab lab) {
        return lab != null && lab.getId() != null && member != null && member.getLab() != null
                && lab.getId().equals(member.getLab().getId())
                && member.getAssociationType() == MemberAssociationType.PERMANENT
                && member.getGrade() != null && TEACHING_GRADES.contains(member.getGrade());
    }

    public static void validate(Member candidate, Lab lab) {
        if (candidate != null && !eligible(candidate, lab)) {
            throw new GlobalException(HttpStatus.BAD_REQUEST,
                    "Le responsable doit être un enseignant-chercheur permanent de ce laboratoire.");
        }
    }

    public static void validateDirectors(Lab lab, Member director, Member deputy) {
        validate(director, lab);
        validate(deputy, lab);
        if (director != null && deputy != null && director.getId().equals(deputy.getId())) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "Le directeur et son adjoint doivent être distincts.");
        }
    }

    static boolean holdsSeat(Member member, Lab lab) {
        return member != null && member.getId() != null && lab != null
                && (member.equals(lab.getDirecteur()) || member.equals(lab.getDirecteurAdjoint()));
    }
}
