package com.ensa.labs.recherche.dao;

import com.ensa.labs.recherche.bean.Publication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PublicationRepository extends JpaRepository<Publication, String> {
    List<Publication> findByLabAcronym(String acronym);
    List<Publication> findByEquipeId(String equipeId);

    @Query("select p.doi from Publication p where p.doi is not null and (p.doiKey is null or p.doiKey = :key) "
            + "and (:excludeId is null or p.id <> :excludeId)")
    List<String> findDoiCandidates(String key, String excludeId);

    /** Records created before the review workflow were already public: mark them validated. */
    @Modifying
    @Query("update Publication p set p.status = com.ensa.labs.recherche.bean.enums.PublicationStatus.VALIDATED where p.status is null")
    int validateLegacyPublications();
}
