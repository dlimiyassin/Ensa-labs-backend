package com.ensa.labs.recherche.mapper;

import com.ensa.labs.recherche.bean.ScientificEvent;
import com.ensa.labs.recherche.dto.ScientificEventDTO;
import org.springframework.stereotype.Component;

@Component
public class ScientificEventMapper {
    public ScientificEventDTO toDto(ScientificEvent event) {
        return new ScientificEventDTO(event.getId(), event.getTitle(), event.getType(), event.getStartDate(), event.getEndDate(),
                event.getLocation(), event.getOrganizers(), event.getLink(), event.getDescription(), event.getImage(),
                event.getLab() != null ? event.getLab().getAcronym() : null);
    }

    /** Copies the editable fields; the lab is set by the service. */
    public void copyToEntity(ScientificEventDTO dto, ScientificEvent event) {
        event.setTitle(dto.title().trim());
        event.setType(dto.type());
        event.setStartDate(dto.startDate());
        event.setEndDate(dto.endDate());
        event.setLocation(blankToNull(dto.location()));
        event.setOrganizers(blankToNull(dto.organizers()));
        event.setLink(blankToNull(dto.link()));
        event.setDescription(blankToNull(dto.description()));
        event.setImage(blankToNull(dto.image()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
