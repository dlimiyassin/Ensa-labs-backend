package com.ensa.labs.recherche.bean.enums;

/** Kinds of scientific publication, each with its own bibliographic fields. */
public enum PublicationType {
    /** Journal article: journal, issue, volume, pages. */
    ARTICLE,
    /** Book: publisher, number of pages, ISBN. */
    BOOK,
    /** Book chapter or conference paper: title of the book / conference, pages. */
    CHAPTER_CONFERENCE
}
