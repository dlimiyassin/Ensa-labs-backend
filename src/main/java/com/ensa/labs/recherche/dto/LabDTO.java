package com.ensa.labs.recherche.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * @param conseilEnseignants     the two permanent teacher-researchers elected to the lab council
 * @param representantDoctorants the doctoral students' representative on the council
 */
public record LabDTO(
        String id,
        @NotBlank String titleFr,
        @NotBlank String titleEn,
        @Size(max = 60) String shortTitle,
        @NotBlank @Size(max = 50) String acronym,
        String university,
        String program,
        LocalDate accreditationStart,
        LocalDate accreditationEnd,
        String establishment,
        @Email String email,
        @Size(max = 4000) String description,
        @Valid SocialLinksDTO socialLinks,
        MemberDTO directeur,
        MemberDTO directeurAdjoint,
        List<MemberDTO> members,
        List<MemberDTO> conseilEnseignants,
        MemberDTO representantDoctorants,
        List<ThematiqueRechercheDTO> thematiquesRecherche,
        List<AxeRechercheDTO> axesRecherche,
        List<EquipmentDTO> equipments,
        List<CompetenceDTO> competences,
        DepartmentDTO department,
        List<EquipeDTO> equipes,
        List<TagDTO> tags
) {
}
