package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;
import java.util.Optional;

// Chap 6 : question 25 - méthode pour trouver les véhicules par agence avant suppression
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByAgenceIdAgence(Long idAgence);
    // Atelier 11 - Question 7 : Recherche véhicules par tarif journalier >= valeur, triés du plus grand au plus petit
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(Double tarifJournalier);
    // Atelier 11 - Question 10 : Recherche véhicule par immatriculation avec JPQL
    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :immatriculation")
    Optional<Vehicule> findByImmatriculation(@Param("immatriculation") String immatriculation);
    // Atelier 11 - Question 11 : Recherche véhicules dont l'effectif de l'agence est >= un nombre donné
    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectif")
    List<Vehicule> findByAgenceEffectifGreaterThanEqual(@Param("effectif") Integer effectif);
    // Atelier 11 - Question 12 : Retourner la liste des marques distinctes
    @Query("SELECT DISTINCT v.marque FROM Vehicule v")
    List<String> findDistinctMarques();
    // Atelier 11 - Question 13 : Véhicules dont le tarif journalier est > moyenne, triés du plus grand au plus petit
    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier > (SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) ORDER BY v.tarifJournalier DESC")
    List<Vehicule> findByTarifJournalierGreaterThanAverageOrderByTarifJournalierDesc();
}
