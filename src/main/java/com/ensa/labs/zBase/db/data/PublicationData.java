package com.ensa.labs.zBase.db.data;

import com.ensa.labs.recherche.bean.enums.PublicationType;

import java.util.List;

/** A seeded publication; the fields that do not apply to its type stay null. */
public record PublicationData(
        String labAcronym,
        PublicationType type,
        String title,
        Integer year,
        List<String> authors,
        String journal,
        String issue,
        String volume,
        String publisher,
        Integer pageCount,
        String isbn,
        String containerTitle,
        String pageStart,
        String pageEnd,
        String doi
) {
    public static PublicationData article(String lab, String title, Integer year, List<String> authors, String journal,
                                          String issue, String volume, String pageStart, String pageEnd, String doi) {
        return new PublicationData(lab, PublicationType.ARTICLE, title, year, authors, journal, issue, volume,
                null, null, null, null, pageStart, pageEnd, doi);
    }

    public static PublicationData book(String lab, String title, Integer year, List<String> authors, String publisher,
                                       Integer pageCount, String isbn, String doi) {
        return new PublicationData(lab, PublicationType.BOOK, title, year, authors, null, null, null,
                publisher, pageCount, isbn, null, null, null, doi);
    }

    public static PublicationData chapter(String lab, String title, Integer year, List<String> authors, String containerTitle,
                                          String pageStart, String pageEnd, String doi) {
        return new PublicationData(lab, PublicationType.CHAPTER_CONFERENCE, title, year, authors, null, null, null,
                null, null, null, containerTitle, pageStart, pageEnd, doi);
    }
}
