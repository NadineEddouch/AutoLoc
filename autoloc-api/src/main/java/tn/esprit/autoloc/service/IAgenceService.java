package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;

import java.util.List;

// Chap 5: Question 5
// Chap 5: Question 16 - hérite de IGenericService
// Chap 8: Question 8 - méthode simuler
// Chap 9: Question 12 - méthode ajouterEmployes
public interface IAgenceService extends IGenericService<Agence, Long> {
    boolean hasVehicules(Long id);
    String simuler(Long agenceId, int nombreJours, VehiculeOffre offre);
    Agence ajouterEmployes(Long agenceId, List<Employe> nouveauxEmployes);
    // Atelier 11 - Question 4 : Recherche par nom exact
    Agence findByNom(String nom);
    // Atelier 11 - Question 6 : Recherche par partie d'adresse
    List<Agence> findByAdresseContaining(String adresse);
    // Atelier 11 - Question 15 : Retourner la liste des agences avec leur nombre de véhicules
    List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount();
    // Atelier 12-13 - Question 9 : Retourner la liste des agences avec leur nombre d'employés
    List<AgenceDTO> findAgencesWithEmployeCount();
    void checkEffectif();
}
