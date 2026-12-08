package com.ensa.labs.recherche.ws;

import com.ensa.labs.recherche.dto.ProductionDTO;
import com.ensa.labs.recherche.service.ProductionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only: the production of a lab is computed from its publications, theses, events and formations. */
@RestController
@RequestMapping("/api/productions")
public class ProductionController {
    private final ProductionService productionService;

    public ProductionController(ProductionService productionService) {
        this.productionService = productionService;
    }

    @GetMapping("/lab/{labAcronym}")
    public ProductionDTO findByLabAcronym(@PathVariable String labAcronym) { return productionService.findByLabAcronym(labAcronym); }
}
