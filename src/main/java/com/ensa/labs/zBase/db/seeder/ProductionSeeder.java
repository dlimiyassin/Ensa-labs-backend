package com.ensa.labs.zBase.db.seeder;

import com.ensa.labs.recherche.bean.Formation;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Publication;
import com.ensa.labs.recherche.bean.ScientificEvent;
import com.ensa.labs.recherche.bean.Thesis;
import com.ensa.labs.recherche.bean.enums.PublicationStatus;
import com.ensa.labs.recherche.dao.FormationRepository;
import com.ensa.labs.recherche.dao.PublicationRepository;
import com.ensa.labs.recherche.dao.ScientificEventRepository;
import com.ensa.labs.recherche.dao.ThesisRepository;
import com.ensa.labs.zBase.db.data.EventData;
import com.ensa.labs.zBase.db.data.FormationData;
import com.ensa.labs.zBase.db.data.LabData;
import com.ensa.labs.zBase.db.data.PublicationData;
import com.ensa.labs.zBase.db.data.ThesisData;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;

/** Seeds the scientific production of a lab: publications, theses, events and formations. */
@Component
public class ProductionSeeder {

    private final PublicationRepository publicationRepository;
    private final ThesisRepository thesisRepository;
    private final ScientificEventRepository eventRepository;
    private final FormationRepository formationRepository;

    public ProductionSeeder(PublicationRepository publicationRepository, ThesisRepository thesisRepository,
                            ScientificEventRepository eventRepository, FormationRepository formationRepository) {
        this.publicationRepository = publicationRepository;
        this.thesisRepository = thesisRepository;
        this.eventRepository = eventRepository;
        this.formationRepository = formationRepository;
    }

    public void seed(Lab lab) {
        String acronym = lab.getAcronym();
        for (PublicationData d : LabData.PUBLICATIONS) {
            if (!acronym.equalsIgnoreCase(d.labAcronym())) continue;
            Publication p = new Publication();
            p.setLab(lab);
            p.setType(d.type());
            p.setTitle(d.title());
            p.setPublicationYear(d.year());
            p.setAuthors(new ArrayList<>(d.authors()));
            p.setJournal(d.journal());
            p.setIssue(d.issue());
            p.setVolume(d.volume());
            p.setPublisher(d.publisher());
            p.setPageCount(d.pageCount());
            p.setIsbn(d.isbn());
            p.setContainerTitle(d.containerTitle());
            p.setPageStart(d.pageStart());
            p.setPageEnd(d.pageEnd());
            p.setDoi(d.doi());
            p.setStatus(PublicationStatus.VALIDATED);
            p.setSubmittedAt(LocalDateTime.now());
            p.setValidatedAt(LocalDateTime.now());
            publicationRepository.save(p);
        }
        for (ThesisData d : LabData.THESES) {
            if (!acronym.equalsIgnoreCase(d.labAcronym())) continue;
            Thesis t = new Thesis();
            t.setLab(lab);
            t.setAuthor(d.author());
            t.setTitle(d.title());
            t.setSupervisor(d.supervisor());
            t.setStatus(d.status());
            t.setRegistrationYear(d.registrationYear());
            t.setDefenseDate(d.defenseDate());
            thesisRepository.save(t);
        }
        for (EventData d : LabData.EVENTS) {
            if (!acronym.equalsIgnoreCase(d.labAcronym())) continue;
            ScientificEvent e = new ScientificEvent();
            e.setLab(lab);
            e.setTitle(d.title());
            e.setType(d.type());
            e.setStartDate(d.startDate());
            e.setEndDate(d.endDate());
            e.setLocation(d.location());
            e.setOrganizers(d.organizers());
            e.setDescription(d.description());
            eventRepository.save(e);
        }
        for (FormationData d : LabData.FORMATIONS) {
            if (!acronym.equalsIgnoreCase(d.labAcronym())) continue;
            Formation f = new Formation();
            f.setLab(lab);
            f.setTitle(d.title());
            f.setType(d.type());
            f.setLevel(d.level());
            f.setSpeciality(d.speciality());
            f.setDuration(d.duration());
            f.setDescription(d.description());
            f.setLink(d.link());
            formationRepository.save(f);
        }
    }
}
