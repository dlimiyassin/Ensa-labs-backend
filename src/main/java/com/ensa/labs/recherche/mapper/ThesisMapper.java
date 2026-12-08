package com.ensa.labs.recherche.mapper;

import com.ensa.labs.recherche.bean.Thesis;
import com.ensa.labs.recherche.bean.enums.ThesisStatus;
import com.ensa.labs.recherche.dto.ThesisDTO;
import org.springframework.stereotype.Component;

@Component
public class ThesisMapper {
    public ThesisDTO toDto(Thesis thesis) {
        return new ThesisDTO(thesis.getId(), thesis.getAuthor(), thesis.getTitle(), thesis.getStatus(),
                thesis.getRegistrationYear(), thesis.getDefenseDate(), thesis.getSupervisor(), thesis.getCoSupervisor(),
                thesis.getLab() != null ? thesis.getLab().getAcronym() : null);
    }

    /** A thesis in progress has no defense date. */
    public void copyToEntity(ThesisDTO dto, Thesis thesis) {
        thesis.setAuthor(dto.author().trim());
        thesis.setTitle(dto.title().trim());
        thesis.setStatus(dto.status());
        thesis.setRegistrationYear(dto.registrationYear());
        thesis.setDefenseDate(dto.status() == ThesisStatus.DEFENDED ? dto.defenseDate() : null);
        thesis.setSupervisor(blankToNull(dto.supervisor()));
        thesis.setCoSupervisor(blankToNull(dto.coSupervisor()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
