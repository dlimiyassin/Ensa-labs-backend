package com.ensa.labs.recherche.service;

import com.ensa.labs.exception.ResourceNotFoundException;
import com.ensa.labs.recherche.bean.Publication;
import com.ensa.labs.recherche.bean.Thesis;
import com.ensa.labs.recherche.dao.FormationRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.PublicationRepository;
import com.ensa.labs.recherche.dao.ScientificEventRepository;
import com.ensa.labs.recherche.dao.ThesisRepository;
import com.ensa.labs.recherche.dto.ProductionDTO;
import com.ensa.labs.recherche.mapper.FormationMapper;
import com.ensa.labs.recherche.mapper.PublicationMapper;
import com.ensa.labs.recherche.mapper.ScientificEventMapper;
import com.ensa.labs.recherche.mapper.ThesisMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

/**
 * The scientific production of a lab shown on the public "Productions" page: validated
 * publications (articles, books, chapters / conference papers), theses, scientific events
 * and formations. It is read from the records themselves; nothing has to be attached to it.
 */
@Service
public class ProductionService {
    private final LabRepository labRepository;
    private final PublicationRepository publicationRepository;
    private final ThesisRepository thesisRepository;
    private final ScientificEventRepository eventRepository;
    private final FormationRepository formationRepository;
    private final PublicationMapper publicationMapper;
    private final ThesisMapper thesisMapper;
    private final ScientificEventMapper eventMapper;
    private final FormationMapper formationMapper;

    public ProductionService(LabRepository labRepository, PublicationRepository publicationRepository, ThesisRepository thesisRepository,
                             ScientificEventRepository eventRepository, FormationRepository formationRepository,
                             PublicationMapper publicationMapper, ThesisMapper thesisMapper,
                             ScientificEventMapper eventMapper, FormationMapper formationMapper) {
        this.labRepository = labRepository;
        this.publicationRepository = publicationRepository;
        this.thesisRepository = thesisRepository;
        this.eventRepository = eventRepository;
        this.formationRepository = formationRepository;
        this.publicationMapper = publicationMapper;
        this.thesisMapper = thesisMapper;
        this.eventMapper = eventMapper;
        this.formationMapper = formationMapper;
    }

    @Transactional(readOnly = true)
    public ProductionDTO findByLabAcronym(String acronym) {
        String labAcronym = labRepository.findByAcronym(acronym)
                .orElseThrow(() -> new ResourceNotFoundException("Lab", "acronym", acronym))
                .getAcronym();
        return new ProductionDTO(
                labAcronym,
                publicationRepository.findByLabAcronym(labAcronym).stream()
                        .filter(Publication::isPublic)
                        .sorted(Comparator.comparing(Publication::getPublicationYear, Comparator.nullsLast(Comparator.reverseOrder())))
                        .map(publicationMapper::toDto)
                        .toList(),
                thesisRepository.findByLabAcronym(labAcronym).stream()
                        .sorted(Comparator.comparing(Thesis::getRegistrationYear, Comparator.nullsLast(Comparator.reverseOrder())))
                        .map(thesisMapper::toDto)
                        .toList(),
                eventRepository.findByLabAcronymOrderByStartDateDesc(labAcronym).stream().map(eventMapper::toDto).toList(),
                formationRepository.findByLabAcronymOrderByTitleAsc(labAcronym).stream().map(formationMapper::toDto).toList()
        );
    }
}
