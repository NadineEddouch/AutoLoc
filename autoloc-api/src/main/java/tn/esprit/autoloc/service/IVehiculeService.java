package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

// Chap 5: Question 20
// Chap 8: Question 6-7 - méthode calculTarif avec paramètre offre
// Chap 9: Question 1 - méthode désaffecter
// Chap 9: Question 4 - méthode affecterAgence
// Chap 9: Question 6 - méthode affecterEquipement
public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Long vehiculeId, int nombreJours, VehiculeOffre offre);
    void desaffecter(Long vehiculeId);
    void affecterAgence(Long vehiculeId, Long agenceId);
    void affecterEquipement(Long vehiculeId, Long equipementId);
    // Atelier 11 - Question 7 : Recherche véhicules par tarif journalier >= valeur, triés du plus grand au plus petit
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(Double tarifJournalier);
    // Atelier 11 - Question 10 : Recherche véhicule par immatriculation
    Vehicule findByImmatriculation(String immatriculation);
    // Atelier 11 - Question 11 : Recherche véhicules dont l'effectif de l'agence est >= un nombre donné
    List<Vehicule> findByAgenceEffectifGreaterThanEqual(Integer effectif);
    // Atelier 11 - Question 12 : Retourner la liste des marques distinctes
    List<String> findDistinctMarques();
    // Atelier 11 - Question 13 : Véhicules dont le tarif journalier est > moyenne, triés du plus grand au plus petit
    List<Vehicule> findByTarifJournalierGreaterThanAverageOrderByTarifJournalierDesc();
    // Atelier 11 - Question 16 : Ajouter un véhicule par défaut avec la date en cours dans l'immatriculation
    Vehicule createDefaultVehicule();
}
