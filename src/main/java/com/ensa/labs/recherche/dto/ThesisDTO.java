package com.ensa.labs.recherche.dto;

import com.ensa.labs.recherche.bean.enums.ThesisStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * @param author      doctoral student ("doctorant")
 * @param title       subject of the thesis ("sujet")
 * @param defenseDate required once the thesis is DEFENDED
 * @param supervisor  supervisor ("encadrant")
 */
public record ThesisDTO(
        String id,
        @NotBlank @Size(max = 255) String author,
        @NotBlank @Size(max = 2000) String title,
        @NotNull ThesisStatus status,
        @Min(1950) @Max(2100) Integer registrationYear,
        LocalDate defenseDate,
        @Size(max = 255) String supervisor,
        @Size(max = 255) String coSupervisor,
        @NotBlank String labAcronym
) {
}
