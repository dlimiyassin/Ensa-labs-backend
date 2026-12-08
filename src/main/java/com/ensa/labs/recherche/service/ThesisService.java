package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.exception.ResourceNotFoundException;
import com.ensa.labs.recherche.bean.Thesis;
import com.ensa.labs.recherche.bean.enums.ThesisStatus;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.ThesisRepository;
import com.ensa.labs.recherche.dto.ThesisDTO;
import com.ensa.labs.recherche.mapper.ThesisMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Theses of a lab, in progress or defended. Edited by the lab director and its team leaders. */
@Service
public class ThesisService {
    private final ThesisRepository thesisRepository;
    private final LabRepository labRepository;
    private final ThesisMapper thesisMapper;
    private final AccessControlService accessControlService;

    public ThesisService(ThesisRepository thesisRepository, LabRepository labRepository, ThesisMapper thesisMapper, AccessControlService accessControlService) {
        this.thesisRepository = thesisRepository;
        this.labRepository = labRepository;
        this.thesisMapper = thesisMapper;
        this.accessControlService = accessControlService;
    }

    public List<ThesisDTO> findAll() { return thesisRepository.findAll().stream().map(thesisMapper::toDto).toList(); }

    public ThesisDTO findById(String id) { return thesisMapper.toDto(get(id)); }

    public List<ThesisDTO> findByLabAcronym(String acronym) { return thesisRepository.findByLabAcronym(acronym).stream().map(thesisMapper::toDto).toList(); }

    @Transactional
    public ThesisDTO create(ThesisDTO dto) {
        accessControlService.assertCanEditLabProduction(dto.labAcronym());
        assertDefenseDate(dto);
        Thesis thesis = new Thesis();
        thesisMapper.copyToEntity(dto, thesis);
        thesis.setLab(labRepository.findByAcronym(dto.labAcronym()).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", dto.labAcronym())));
        return thesisMapper.toDto(thesisRepository.save(thesis));
    }

    @Transactional
    public ThesisDTO update(String id, ThesisDTO dto) {
        Thesis thesis = get(id);
        accessControlService.assertCanEditLabProduction(thesis.getLab().getAcronym());
        accessControlService.assertCanEditLabProduction(dto.labAcronym());
        assertDefenseDate(dto);
        thesisMapper.copyToEntity(dto, thesis);
        thesis.setLab(labRepository.findByAcronym(dto.labAcronym()).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", dto.labAcronym())));
        return thesisMapper.toDto(thesisRepository.save(thesis));
    }

    @Transactional
    public void delete(String id) {
        Thesis thesis = get(id);
        accessControlService.assertCanManageLab(thesis.getLab().getAcronym());
        thesisRepository.delete(thesis);
    }

    private static void assertDefenseDate(ThesisDTO dto) {
        if (dto.status() == ThesisStatus.DEFENDED && dto.defenseDate() == null) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "A defended thesis needs its defense date");
        }
    }

    private Thesis get(String id) { return thesisRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Thesis", "id", id)); }
}
