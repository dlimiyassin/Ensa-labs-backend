package com.ensa.labs.recherche.dao;

import com.ensa.labs.recherche.bean.Formation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormationRepository extends JpaRepository<Formation, String> {
    List<Formation> findByLabAcronymOrderByTitleAsc(String acronym);
}
