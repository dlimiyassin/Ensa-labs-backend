package com.ensa.labs.zBase.db.data;

import com.ensa.labs.recherche.bean.enums.ThesisStatus;

import java.time.LocalDate;

/** A seeded thesis: author = doctoral student, title = subject, supervisor = "encadrant". */
public record ThesisData(
        String labAcronym,
        String author,
        String title,
        String supervisor,
        ThesisStatus status,
        Integer registrationYear,
        LocalDate defenseDate
) {
}
