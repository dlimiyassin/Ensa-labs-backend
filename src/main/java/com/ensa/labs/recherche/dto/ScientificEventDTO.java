package com.ensa.labs.recherche.dto;

import com.ensa.labs.recherche.bean.enums.ScientificEventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** @param image poster or picture path relative to the upload directory */
public record ScientificEventDTO(
        String id,
        @NotBlank @Size(max = 500) String title,
        @NotNull ScientificEventType type,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @Size(max = 255) String location,
        @Size(max = 1000) String organizers,
        @Size(max = 1000) @Pattern(regexp = "^https?://\\S+$", message = "must be a web address starting with http:// or https://") String link,
        @Size(max = 4000) String description,
        String image,
        @NotBlank String labAcronym
) {
}
