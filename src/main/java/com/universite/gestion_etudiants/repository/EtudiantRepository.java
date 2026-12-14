package com.universite.gestion_etudiants.repository;

import com.universite.gestion_etudiants.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository
        extends JpaRepository<Etudiant, Long> {
}