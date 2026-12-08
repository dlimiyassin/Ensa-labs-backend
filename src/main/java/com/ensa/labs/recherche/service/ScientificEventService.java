package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.exception.ResourceNotFoundException;
import com.ensa.labs.recherche.bean.ScientificEvent;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.ScientificEventRepository;
import com.ensa.labs.recherche.dto.ScientificEventDTO;
import com.ensa.labs.recherche.mapper.ScientificEventMapper;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Scientific events of a lab. Added and edited by the lab director and its team leaders, deleted by the director. */
@Service
public class ScientificEventService {
    private final ScientificEventRepository eventRepository;
    private final LabRepository labRepository;
    private final ScientificEventMapper eventMapper;
    private final AccessControlService accessControlService;

    public ScientificEventService(ScientificEventRepository eventRepository, LabRepository labRepository,
                                  ScientificEventMapper eventMapper, AccessControlService accessControlService) {
        this.eventRepository = eventRepository;
        this.labRepository = labRepository;
        this.eventMapper = eventMapper;
        this.accessControlService = accessControlService;
    }

    public List<ScientificEventDTO> findAll() {
        return eventRepository.findAll(Sort.by(Sort.Direction.DESC, "startDate")).stream().map(eventMapper::toDto).toList();
    }

    public ScientificEventDTO findById(String id) { return eventMapper.toDto(get(id)); }

    public List<ScientificEventDTO> findByLabAcronym(String acronym) {
        return eventRepository.findByLabAcronymOrderByStartDateDesc(acronym).stream().map(eventMapper::toDto).toList();
    }

    @Transactional
    public ScientificEventDTO create(ScientificEventDTO dto) {
        accessControlService.assertCanEditLabProduction(dto.labAcronym());
        assertDates(dto);
        ScientificEvent event = new ScientificEvent();
        eventMapper.copyToEntity(dto, event);
        event.setLab(labRepository.findByAcronym(dto.labAcronym()).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", dto.labAcronym())));
        return eventMapper.toDto(eventRepository.save(event));
    }

    @Transactional
    public ScientificEventDTO update(String id, ScientificEventDTO dto) {
        ScientificEvent event = get(id);
        accessControlService.assertCanEditLabProduction(event.getLab().getAcronym());
        accessControlService.assertCanEditLabProduction(dto.labAcronym());
        assertDates(dto);
        eventMapper.copyToEntity(dto, event);
        event.setLab(labRepository.findByAcronym(dto.labAcronym()).orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", dto.labAcronym())));
        return eventMapper.toDto(eventRepository.save(event));
    }

    @Transactional
    public void delete(String id) {
        ScientificEvent event = get(id);
        accessControlService.assertCanManageLab(event.getLab().getAcronym());
        eventRepository.delete(event);
    }

    private static void assertDates(ScientificEventDTO dto) {
        if (dto.endDate() != null && dto.endDate().isBefore(dto.startDate())) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "The end date is before the start date");
        }
    }

    private ScientificEvent get(String id) {
        return eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("ScientificEvent", "id", id));
    }
}
