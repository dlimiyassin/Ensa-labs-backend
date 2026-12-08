package com.ensa.labs.recherche.dao;

import com.ensa.labs.recherche.bean.ScientificEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScientificEventRepository extends JpaRepository<ScientificEvent, String> {
    List<ScientificEvent> findByLabAcronymOrderByStartDateDesc(String acronym);
}
