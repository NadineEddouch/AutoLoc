package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceEmployeCountDTO;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;

import java.util.List;
import java.util.Optional;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    // Atelier 11 - Question 3 : Recherche agence par nom exact
    Optional<Agence> findByNom(String nom);
    // Atelier 11 - Question 6 : Recherche agences par partie d'adresse
    List<Agence> findByAdresseContaining(String adresse);
    // Atelier 11 - Question 15 : Retourner la liste des agences avec leur nombre de véhicules
    @Query("SELECT a.idAgence as idAgence, a.nom as nom, a.ville as ville, SIZE(a.vehicules) as nombreVehicules FROM Agence a")
    List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount();
    // Atelier 12-13 - Question 9 : Retourner la liste des agences avec leur nombre d'employés
    @Query("SELECT a.idAgence as idAgence, a.nom as nom, a.ville as ville, a.adresse as adresse, a.telephone as telephone, a.effectif as effectif, SIZE(a.employes) as nbEmployes FROM Agence a")
    List<AgenceEmployeCountDTO> findAgencesWithEmployeCount();
}
