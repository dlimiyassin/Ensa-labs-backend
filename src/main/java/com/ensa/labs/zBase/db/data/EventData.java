package com.ensa.labs.zBase.db.data;

import com.ensa.labs.recherche.bean.enums.ScientificEventType;

import java.time.LocalDate;

/** A seeded scientific event. */
public record EventData(
        String labAcronym,
        String title,
        ScientificEventType type,
        LocalDate startDate,
        LocalDate endDate,
        String location,
        String organizers,
        String description
) {
}
