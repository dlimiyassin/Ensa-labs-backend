package com.ensa.labs.recherche.ws;

import com.ensa.labs.recherche.dto.ScientificEventDTO;
import com.ensa.labs.recherche.service.ScientificEventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scientific-events")
public class ScientificEventController {
    private final ScientificEventService eventService;

    public ScientificEventController(ScientificEventService eventService) { this.eventService = eventService; }

    @GetMapping
    public List<ScientificEventDTO> findAll() { return eventService.findAll(); }

    @GetMapping("/{id}")
    public ScientificEventDTO findById(@PathVariable String id) { return eventService.findById(id); }

    @GetMapping("/lab/{labAcronym}")
    public List<ScientificEventDTO> findByLabAcronym(@PathVariable String labAcronym) { return eventService.findByLabAcronym(labAcronym); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Authorities.PRODUCTION_EDITORS)
    public ScientificEventDTO create(@Valid @RequestBody ScientificEventDTO dto) { return eventService.create(dto); }

    @PutMapping("/{id}")
    @PreAuthorize(Authorities.PRODUCTION_EDITORS)
    public ScientificEventDTO update(@PathVariable String id, @Valid @RequestBody ScientificEventDTO dto) { return eventService.update(id, dto); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Authorities.LAB_MANAGERS)
    public void delete(@PathVariable String id) { eventService.delete(id); }
}
