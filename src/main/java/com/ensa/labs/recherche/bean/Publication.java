package com.ensa.labs.recherche.bean;

import com.ensa.labs.recherche.bean.enums.PublicationStatus;
import com.ensa.labs.recherche.bean.enums.PublicationType;
import com.ensa.labs.zBase.security.bean.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "publications")
public class Publication {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 2000)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PublicationType type;

    private Integer publicationYear;

    @ElementCollection
    @CollectionTable(name = "publication_authors", joinColumns = @JoinColumn(name = "publication_id"))
    @OrderBy("position ASC")
    private List<PublicationAuthor> authorEntries = new ArrayList<>();

    public List<String> getAuthors() {
        return authorEntries.stream().map(PublicationAuthor::name).toList();
    }

    public void setAuthors(List<String> names) {
        authorEntries.clear();
        for (String name : names) {
            authorEntries.add(new PublicationAuthor(name, authorEntries.size(), null));
        }
    }

    // ----- article -----
    /** Journal ("revue"). */
    private String journal;

    /** Issue number ("numéro"). */
    @Column(length = 50)
    private String issue;

    @Column(length = 50)
    private String volume;

    // ----- book -----
    /** Publisher ("éditeur"). */
    private String publisher;

    /** Number of pages of the book. */
    private Integer pageCount;

    @Column(length = 30)
    private String isbn;

    // ----- chapter / conference paper -----
    /** Title of the book holding the chapter, or of the conference ("titre livre / conférence"). */
    @Column(length = 1000)
    private String containerTitle;

    // ----- article and chapter / conference: page range -----
    @Column(length = 20)
    private String pageStart;

    @Column(length = 20)
    private String pageEnd;

    private String doi;

    /** Nullable for legacy records. Concurrent submissions share the same canonical key. */
    @Column(unique = true)
    private String doiKey;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    /** Author account of the record; researchers may only update their own publications. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    /** Review state; null only for rows created before the workflow existed (treated as validated). */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PublicationStatus status;

    /** Reviewer's note: the reason of a rejection, or an optional remark on approval. */
    @Column(length = 2000)
    private String reviewComment;

    /** Account that approved or rejected the record last. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by_id")
    private User validatedBy;

    private LocalDateTime validatedAt;

    /** Last time the author submitted (created or edited) the record. */
    private LocalDateTime submittedAt;

    public boolean isPublic() {
        return status == null || status == PublicationStatus.VALIDATED;
    }

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Publication that)) return false; return Objects.equals(getId(), that.getId());}    
    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
