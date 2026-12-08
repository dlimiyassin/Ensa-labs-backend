package com.ensa.labs.recherche.dto;

import java.util.List;

/**
 * Scientific production of a lab, as shown on the public "Productions" page. Only validated
 * publications are included; the page groups them by type and the theses by status.
 */
public record ProductionDTO(
        String labAcronym,
        List<PublicationDTO> publications,
        List<ThesisDTO> theses,
        List<ScientificEventDTO> events,
        List<FormationDTO> formations
) {
}
