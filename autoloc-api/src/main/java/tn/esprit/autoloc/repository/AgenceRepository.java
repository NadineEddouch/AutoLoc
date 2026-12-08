package tn.esprit.autoloc.repository;

import org.springframework.data.repository.CrudRepository;
import tn.esprit.autoloc.domain.Agence;

import java.util.Optional;

public interface AgenceRepository extends CrudRepository<Agence, Long> {
    // Atelier 11 - Question 3 : Recherche agence par nom exact
    Optional<Agence> findFirstByNom(String nom);
}
