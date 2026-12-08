package com.ensa.labs.zBase.db.data;

import com.ensa.labs.recherche.bean.enums.FormationLevel;
import com.ensa.labs.recherche.bean.enums.FormationType;

/** A seeded formation. */
public record FormationData(
        String labAcronym,
        String title,
        FormationType type,
        FormationLevel level,
        String speciality,
        String duration,
        String description,
        String link
) {
}
