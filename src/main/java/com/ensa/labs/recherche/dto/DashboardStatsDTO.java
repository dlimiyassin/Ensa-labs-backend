package com.ensa.labs.recherche.dto;

/**
 * Counters displayed on the dashboard home, scoped to one lab when labAcronym is set.
 * Publication counters (articles, books, chapters) count validated records; pendingReviews
 * counts the records waiting for the caller's approval.
 */
public record DashboardStatsDTO(
        String labAcronym,
        long labs,
        long members,
        long equipes,
        long articles,
        long books,
        long chapters,
        long thesesOngoing,
        long thesesDefended,
        long events,
        long formations,
        long collaborations,
        long equipments,
        long competences,
        long pendingReviews
) {
}
