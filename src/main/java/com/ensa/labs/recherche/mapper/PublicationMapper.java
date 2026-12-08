package com.ensa.labs.recherche.mapper;

import com.ensa.labs.recherche.bean.Publication;
import com.ensa.labs.recherche.bean.enums.PublicationType;
import com.ensa.labs.recherche.dto.PublicationDTO;
import com.ensa.labs.zBase.security.bean.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class PublicationMapper {

    /** Public view: bibliographic data only, no review details. */
    public PublicationDTO toDto(Publication publication) {
        return new PublicationDTO(
                publication.getId(),
                publication.getTitle(),
                publication.getType(),
                publication.getPublicationYear(),
                publication.getAuthors(),
                publication.getJournal(),
                publication.getIssue(),
                publication.getVolume(),
                publication.getPublisher(),
                publication.getPageCount(),
                publication.getIsbn(),
                publication.getContainerTitle(),
                publication.getPageStart(),
                publication.getPageEnd(),
                publication.getDoi(),
                publication.getLab() != null ? publication.getLab().getAcronym() : null,
                publication.getEquipe() != null ? publication.getEquipe().getId() : null,
                null,
                null, null, null, null, null, null, null
        );
    }

    /** Dashboard view: includes the review state and who did what. */
    public PublicationDTO toManagementDto(Publication publication, boolean canReview) {
        return new PublicationDTO(
                publication.getId(),
                publication.getTitle(),
                publication.getType(),
                publication.getPublicationYear(),
                publication.getAuthors(),
                publication.getJournal(),
                publication.getIssue(),
                publication.getVolume(),
                publication.getPublisher(),
                publication.getPageCount(),
                publication.getIsbn(),
                publication.getContainerTitle(),
                publication.getPageStart(),
                publication.getPageEnd(),
                publication.getDoi(),
                publication.getLab() != null ? publication.getLab().getAcronym() : null,
                publication.getEquipe() != null ? publication.getEquipe().getId() : null,
                publication.getCreatedBy() != null ? publication.getCreatedBy().getUsername() : null,
                publication.getStatus(),
                publication.getReviewComment(),
                displayName(publication.getCreatedBy()),
                displayName(publication.getValidatedBy()),
                publication.getValidatedAt(),
                publication.getSubmittedAt(),
                canReview
        );
    }

    /** Copies the bibliographic fields, keeping only those of the publication's type. */
    public void copyFields(PublicationDTO dto, Publication publication) {
        PublicationType type = dto.type();
        publication.setTitle(dto.title().trim());
        publication.setType(type);
        publication.setPublicationYear(dto.publicationYear());
        publication.setAuthors(dto.authors() == null ? new ArrayList<>() : new ArrayList<>(dto.authors().stream()
                .filter(author -> author != null && !author.isBlank()).map(String::trim).toList()));
        boolean article = type == PublicationType.ARTICLE;
        boolean book = type == PublicationType.BOOK;
        boolean chapter = type == PublicationType.CHAPTER_CONFERENCE;
        publication.setJournal(article ? blankToNull(dto.journal()) : null);
        publication.setIssue(article ? blankToNull(dto.issue()) : null);
        publication.setVolume(article ? blankToNull(dto.volume()) : null);
        publication.setPublisher(book ? blankToNull(dto.publisher()) : null);
        publication.setPageCount(book ? dto.pageCount() : null);
        publication.setIsbn(book ? blankToNull(dto.isbn()) : null);
        publication.setContainerTitle(chapter ? blankToNull(dto.containerTitle()) : null);
        publication.setPageStart(article || chapter ? blankToNull(dto.pageStart()) : null);
        publication.setPageEnd(article || chapter ? blankToNull(dto.pageEnd()) : null);
        publication.setDoi(cleanDoi(dto.doi()));
    }

    /** Stores the bare DOI ("10.xxxx/...") whatever form was typed. */
    public static String cleanDoi(String doi) {
        String trimmed = blankToNull(doi);
        if (trimmed == null) return null;
        return trimmed.replaceFirst("(?i)^https?://(dx\\.)?doi\\.org/", "").replaceFirst("(?i)^doi:\\s*", "").trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String displayName(User user) {
        if (user == null) return null;
        String fullName = ((user.getFirstName() == null ? "" : user.getFirstName()) + " "
                + (user.getLastName() == null ? "" : user.getLastName())).trim();
        return fullName.isEmpty() ? user.getUsername() : fullName;
    }
}
