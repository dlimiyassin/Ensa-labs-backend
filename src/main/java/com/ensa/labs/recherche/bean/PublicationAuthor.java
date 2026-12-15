package com.ensa.labs.recherche.bean;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Preserve the published name even when a member changes their profile. Legacy rows have no position or link. */
@Embeddable
public record PublicationAuthor(
        @Column(name = "author_name") String name,
        @Column(name = "author_position") Integer position,
        @Column(name = "member_id") String memberId
) {
}
