package com.ensa.labs.recherche.ws;

import com.ensa.labs.recherche.dto.FormationDTO;
import com.ensa.labs.recherche.service.FormationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
public class FormationController {
    private final FormationService formationService;

    public FormationController(FormationService formationService) { this.formationService = formationService; }

    @GetMapping
    public List<FormationDTO> findAll() { return formationService.findAll(); }

    @GetMapping("/{id}")
    public FormationDTO findById(@PathVariable String id) { return formationService.findById(id); }

    @GetMapping("/lab/{labAcronym}")
    public List<FormationDTO> findByLabAcronym(@PathVariable String labAcronym) { return formationService.findByLabAcronym(labAcronym); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Authorities.PRODUCTION_EDITORS)
    public FormationDTO create(@Valid @RequestBody FormationDTO dto) { return formationService.create(dto); }

    @PutMapping("/{id}")
    @PreAuthorize(Authorities.PRODUCTION_EDITORS)
    public FormationDTO update(@PathVariable String id, @Valid @RequestBody FormationDTO dto) { return formationService.update(id, dto); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Authorities.LAB_MANAGERS)
    public void delete(@PathVariable String id) { formationService.delete(id); }
}
