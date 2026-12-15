package com.universite.gestion_etudiants.controller;

import com.universite.gestion_etudiants.model.Etudiant;
import com.universite.gestion_etudiants.repository.EtudiantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantRepository repository;

    public EtudiantController(EtudiantRepository repository) {
        this.repository = repository;
    }

    // READ : afficher tous les étudiants
    @GetMapping
    public List<Etudiant> lister() {
        return repository.findAll();
    }

    // READ : rechercher un étudiant par ID
    @GetMapping("/{id}")
    public ResponseEntity<Etudiant> chercher(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CREATE : ajouter un étudiant
    @PostMapping
    public ResponseEntity<Etudiant> ajouter(@Valid @RequestBody Etudiant etudiant) {
        Etudiant nouveau = repository.save(etudiant);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouveau);
    }

    // UPDATE : modifier un étudiant
    @PutMapping("/{id}")
    public ResponseEntity<Etudiant> modifier(
            @PathVariable Long id,
            @RequestBody Etudiant etudiant) {

        return repository.findById(id).map(e -> {
            e.setNom(etudiant.getNom());
            e.setEmail(etudiant.getEmail());
            return ResponseEntity.ok(repository.save(e));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE : supprimer un étudiant
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}