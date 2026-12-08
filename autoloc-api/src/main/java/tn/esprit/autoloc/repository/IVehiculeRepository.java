package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    // Atelier 11 - Question 7 : Recherche véhicules par tarif journalier >= valeur, triés du plus grand au plus petit
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(Double tarifJournalier);
}
