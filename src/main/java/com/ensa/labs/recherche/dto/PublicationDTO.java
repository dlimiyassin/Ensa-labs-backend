package com.ensa.labs.recherche.dto;

import com.ensa.labs.recherche.bean.enums.PublicationStatus;
import com.ensa.labs.recherche.bean.enums.PublicationType;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Bibliographic fields depend on the type: an ARTICLE uses journal, issue, volume and the page
 * range; a BOOK uses publisher, pageCount and isbn; a CHAPTER_CONFERENCE uses containerTitle
 * (title of the book or of the conference) and the page range. Fields of the other types are
 * cleared when saved.
 * <p>
 * Review fields ({@code status} to {@code canReview}) are read-only: they are set by the
 * server and ignored on create / update. Public endpoints never expose them.
 *
 * @param authorMemberIds member IDs in author order, null for external authors. Omitted on public endpoints.
 * @param createdBy      username of the account that created the record
 * @param createdByName  display name of that account
 * @param validatedBy    display name of the reviewer who approved / rejected the record
 * @param canReview      whether the caller may approve or reject this record (dashboard lists only)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PublicationDTO(
        String id,
        @NotBlank @Size(max = 2000) String title,
        @NotNull PublicationType type,
        @NotNull @Min(1900) @Max(2100) Integer publicationYear,
        @NotEmpty List<@NotBlank @Size(max = 255) String> authors,
        List<String> authorMemberIds,
        @Size(max = 255) String journal,
        @Size(max = 50) String issue,
        @Size(max = 50) String volume,
        @Size(max = 255) String publisher,
        @Min(1) @Max(100000) Integer pageCount,
        @Size(max = 30) String isbn,
        @Size(max = 1000) String containerTitle,
        @Size(max = 20) String pageStart,
        @Size(max = 20) String pageEnd,
        @Size(max = 255) String doi,
        @NotBlank String labAcronym,
        String equipeId,
        String createdBy,
        PublicationStatus status,
        String reviewComment,
        String createdByName,
        String validatedBy,
        LocalDateTime validatedAt,
        LocalDateTime submittedAt,
        Boolean canReview
) {
}
