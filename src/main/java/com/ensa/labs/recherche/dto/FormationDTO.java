package com.ensa.labs.recherche.dto;

import com.ensa.labs.recherche.bean.enums.FormationLevel;
import com.ensa.labs.recherche.bean.enums.FormationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * @param level    "niveau": licence, master...
 * @param duration free text, e.g. "2 ans", "3 jours"
 * @param link     page with the full programme and registration
 */
public record FormationDTO(
        String id,
        @NotBlank @Size(max = 500) String title,
        @NotNull FormationType type,
        FormationLevel level,
        @Size(max = 255) String speciality,
        @Size(max = 100) String duration,
        @Size(max = 4000) String description,
        @Size(max = 1000) String link,
        @NotBlank String labAcronym
) {
}
