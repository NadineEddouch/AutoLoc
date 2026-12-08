package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;
import java.util.Optional;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    // Atelier 11 - Question 3 : Recherche agence par nom exact
    Optional<Agence> findByNom(String nom);
    // Atelier 11 - Question 6 : Recherche agences par partie d'adresse
    List<Agence> findByAdresseContaining(String adresse);
}
