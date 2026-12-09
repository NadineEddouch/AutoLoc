package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceMapper;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;

import java.util.List;

// Chap 6 : question 8 - création de la classe AgenceController
// Chap 6 : question 9 - annotations @RestController et @RequestMapping
// Chap 6 : question 10 - dépendance sur IAgenceService
// Chap 6 : question 11 - méthode findAll avec @GetMapping
// Chap 6 : question 30 - enrichissement de la documentation avec SpringDoc
// Atelier DTO - Question 5 : Utilisation du mapper pour convertir Entité <-> DTO
@Tag(name = "Agences", description = "Gestion des agences de location")
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {
    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @Operation(summary = "Lister toutes les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences trouvée")
    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    // Chap 6 : question 19 - consultation d'une agence par ID via le chemin de l'URL
    @Operation(summary = "Consulter une agence par son ID")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}")
    public AgenceDTO findById(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    // Chap 6 : question 21 - API d'ajout d'une agence (POST)
    @Operation(summary = "Créer une nouvelle agence")
    @ApiResponse(responseCode = "200", description = "Agence créée avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    public AgenceDTO create(@Valid @RequestBody AgenceDTO agenceDTO) {
        Agence agence = agenceMapper.toEntity(agenceDTO);
        return agenceMapper.toDto(agenceService.create(agence));
    }

    // Chap 6 : question 24 - API de modification d'une agence (PUT)
    @Operation(summary = "Modifier une agence existante")
    @ApiResponse(responseCode = "200", description = "Agence modifiée avec succès")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PutMapping("/{id}")
    public AgenceDTO update(@PathVariable Long id, @Valid @RequestBody AgenceDTO agenceDTO) {
        Agence agence = agenceMapper.toEntity(agenceDTO);
        return agenceMapper.toDto(agenceService.update(id, agence));
    }

    // Chap 6 : question 25 - API de suppression d'une agence (DELETE)
    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée avec succès")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    // Chap 8 : question 10 - API de simulation de tarifs d'une agence
    @Operation(summary = "Simuler les tarifs d'une agence")
    @ApiResponse(responseCode = "200", description = "Rapport de simulation généré")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}/simuler")
    public String simuler(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id,
            @Parameter(description = "Nombre de jours de location") @RequestParam int nombreJours,
            @Parameter(description = "Type d'offre (STANDARD, WEEKEND, LONGUE_DUREE)") @RequestParam VehiculeOffre offre) {
        return agenceService.simuler(id, nombreJours, offre);
    }

    // Chap 9: Question 13 - API pour ajouter une liste d'employés à une agence
    @Operation(summary = "Ajouter des employés à une agence")
    @ApiResponse(responseCode = "200", description = "Employés ajoutés avec succès")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @PostMapping("/{id}/ajouter-employes")
    public AgenceDTO ajouterEmployes(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id,
            @RequestBody List<Employe> employes) {
        return agenceMapper.toDto(agenceService.ajouterEmployes(id, employes));
    }

    // Atelier 11 - Question 5 : Recherche par nom exact
    @Operation(summary = "Rechercher une agence par nom exact")
    @GetMapping("/search-by-nom/{nom}")
    public AgenceDTO findByNom(@PathVariable String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    // Atelier 11 - Question 6 : Recherche par partie d'adresse
    @Operation(summary = "Rechercher des agences par partie d'adresse")
    @GetMapping("/search-by-adresse")
    public List<AgenceDTO> findByAdresseContaining(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresseContaining(adresse));
    }

    // Atelier 11 - Question 15 : Retourner la liste des agences avec leur nombre de véhicules
    @Operation(summary = "Lister les agences avec leur nombre de véhicules")
    @GetMapping("/with-vehicule-count")
    public List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount() {
        return agenceService.findAgencesWithVehiculeCount();
    }

    // Atelier 12-13 - Question 9 : Retourner la liste des agences avec leur nombre d'employés
    @Operation(summary = "Lister les agences avec leur nombre d'employés")
    @GetMapping("/with-employe-count")
    public List<AgenceDTO> findAgencesWithEmployeCount() {
        return agenceService.findAgencesWithEmployeCount();
    }
}
