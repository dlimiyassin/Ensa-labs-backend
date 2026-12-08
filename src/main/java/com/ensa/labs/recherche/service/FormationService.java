package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.ResourceNotFoundException;
import com.ensa.labs.recherche.bean.Formation;
import com.ensa.labs.recherche.dao.FormationRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dto.FormationDTO;
import com.ensa.labs.recherche.mapper.FormationMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Formations of a lab. Added and edited by the lab director and its team leaders, deleted by the director. */
@Service
public class FormationService {
    private final FormationRepository formationRepository;
    private final LabRepository labRepository;
    private final FormationMapper formationMapper;
    private final AccessControlService accessControlService;

    public FormationService(FormationRepository formationRepository, LabRepository labRepository,
                            FormationMapper formationMapper, AccessControlService accessControlService) {
        this.formationRepository = formationRepository;
        this.labRepository = labRepository;
        this.formationMapper = formationMapper;
        this.accessControlService = accessControlService;
    }

    public List<FormationDTO> findAll() {
        return formationRepository.findAll(Sort.by("title")).stream().map(formationMapper::toDto).toList();
    }

    public FormationDTO findById(String id) { return formationMapper.toDto(get(id)); }

    public List<FormationDTO> findByLabAcronym(String acronym) {
        return formationRepository.findByLabAcronymOrderByTitleAsc(acronym).stream().map(formationMapper::toDto).toList();
    }

    @Transactional
    public FormationDTO create(FormationDTO dto) {
        accessControlService.assertCanEditLabProduction(dto.labAcronym());
        Formation formation = new Formation();
        formationMapper.copyToEntity(dto, formation);
        formation.setLab(labRepository.findByAcronym(dto.labAcronym()).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", dto.labAcronym())));
        return formationMapper.toDto(formationRepository.save(formation));
    }

    @Transactional
    public FormationDTO update(String id, FormationDTO dto) {
        Formation formation = get(id);
        accessControlService.assertCanEditLabProduction(formation.getLab().getAcronym());
        accessControlService.assertCanEditLabProduction(dto.labAcronym());
        formationMapper.copyToEntity(dto, formation);
        formation.setLab(labRepository.findByAcronym(dto.labAcronym()).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", dto.labAcronym())));
        return formationMapper.toDto(formationRepository.save(formation));
    }

    @Transactional
    public void delete(String id) {
        Formation formation = get(id);
        accessControlService.assertCanManageLab(formation.getLab().getAcronym());
        formationRepository.delete(formation);
    }

    private Formation get(String id) {
        return formationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Formation", "id", id));
    }
}
