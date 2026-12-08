package tn.esprit.autoloc.web.dto;

// Atelier 11 - Question 14 : Interface de projection pour l'agence et le nombre de ses véhicules
public interface AgenceVehiculeCountDTO {
    Long getIdAgence();
    String getNom();
    String getVille();
    Long getNombreVehicules();
}
