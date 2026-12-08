package com.ensa.labs.recherche.mapper;

import com.ensa.labs.recherche.bean.Formation;
import com.ensa.labs.recherche.dto.FormationDTO;
import org.springframework.stereotype.Component;

@Component
public class FormationMapper {
    public FormationDTO toDto(Formation formation) {
        return new FormationDTO(formation.getId(), formation.getTitle(), formation.getType(), formation.getLevel(),
                formation.getSpeciality(), formation.getDuration(), formation.getDescription(), formation.getLink(),
                formation.getLab() != null ? formation.getLab().getAcronym() : null);
    }

    /** Copies the editable fields; the lab is set by the service. */
    public void copyToEntity(FormationDTO dto, Formation formation) {
        formation.setTitle(dto.title().trim());
        formation.setType(dto.type());
        formation.setLevel(dto.level());
        formation.setSpeciality(blankToNull(dto.speciality()));
        formation.setDuration(blankToNull(dto.duration()));
        formation.setDescription(blankToNull(dto.description()));
        formation.setLink(blankToNull(dto.link()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
