package com.ensa.labs.recherche.dto;

import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.bean.enums.MemberGrade;
import com.ensa.labs.recherche.bean.enums.MemberRoleInLab;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * @param email         public contact address shown under the member
 * @param encadrantId   for a doctoral student: the supervising member
 * @param encadrantName that supervisor's name, read-only
 * @param doctorants    names of the doctoral students this member supervises, read-only
 * @param image         profile picture path relative to the upload directory (see /api/files)
 */
public record MemberDTO(
        String id,
        @NotBlank @Size(max = 255) String firstName,
        @NotBlank @Size(max = 255) String lastName,
        MemberGrade grade,
        String speciality,
        String establishment,
        @Email @Size(max = 150) String email,
        MemberAssociationType associationType,
        MemberRoleInLab roleInLab,
        String encadrantId,
        String encadrantName,
        List<String> doctorants,
        @NotBlank String labAcronym,
        String userId,
        String image
) {
}
