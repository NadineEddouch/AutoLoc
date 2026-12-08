package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeMapper;

import java.util.List;

// Chap 6 : question 31 - contrôleur Vehicule
// Atelier DTO - Question 9 : Utilisation du mapper
@Tag(name = "Vehicules", description = "Gestion des véhicules")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {
    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @Operation(summary = "Lister tous les véhicules")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @Operation(summary = "Consulter un véhicule par son ID")
    @GetMapping("/{id}")
    public VehiculeDTO findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @Operation(summary = "Créer un nouveau véhicule")
    @PostMapping
    public VehiculeDTO create(@Valid @RequestBody VehiculeDTO vehiculeDTO) {
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        return vehiculeMapper.toDto(vehiculeService.create(vehicule));
    }

    @Operation(summary = "Modifier un véhicule existant")
    @PutMapping("/{id}")
    public VehiculeDTO update(@PathVariable Long id, @Valid @RequestBody VehiculeDTO vehiculeDTO) {
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        return vehiculeMapper.toDto(vehiculeService.update(id, vehicule));
    }

    @Operation(summary = "Supprimer un véhicule")
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // Chap 9: Question 2 - API pour désaffecter un véhicule de son agence
    @Operation(summary = "Désaffecter un véhicule de son agence")
    @ApiResponse(responseCode = "200", description = "Véhicule désaffecté avec succès")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{id}/desaffecter")
    public void desaffecter(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.desaffecter(id);
    }

    // Chap 9: Question 5 - API pour affecter une agence à un véhicule
    @Operation(summary = "Affecter une agence à un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule affecté à l'agence avec succès")
    @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable")
    @PutMapping("/{vehiculeId}/affecter/{agenceId}")
    public void affecterAgence(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long vehiculeId,
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long agenceId) {
        vehiculeService.affecterAgence(vehiculeId, agenceId);
    }

    // Chap 9: Question 7 - API pour affecter un équipement à un véhicule
    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponse(responseCode = "200", description = "Équipement affecté au véhicule avec succès")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    @PutMapping("/{vehiculeId}/affecter-equipement/{equipementId}")
    public void affecterEquipement(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long vehiculeId,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long equipementId) {
        vehiculeService.affecterEquipement(vehiculeId, equipementId);
    }

    // Atelier 11 - Question 7 : Recherche véhicules par tarif journalier >= valeur, triés du plus grand au plus petit
    @Operation(summary = "Rechercher des véhicules par tarif journalier minimum")
    @GetMapping("/search-by-tarif")
    public List<VehiculeDTO> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(
            @Parameter(description = "Tarif journalier minimum") @RequestParam Double tarifJournalier) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarifJournalier));
    }

    // Atelier 11 - Question 10 : Recherche véhicule par immatriculation
    @Operation(summary = "Rechercher un véhicule par immatriculation")
    @GetMapping("/search-by-immatriculation/{immatriculation}")
    public VehiculeDTO findByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.findByImmatriculation(immatriculation));
    }

    // Atelier 11 - Question 11 : Recherche véhicules dont l'effectif de l'agence est >= un nombre donné
    @Operation(summary = "Rechercher des véhicules par effectif minimum de l'agence")
    @GetMapping("/search-by-agence-effectif")
    public List<VehiculeDTO> findByAgenceEffectifGreaterThanEqual(
            @Parameter(description = "Effectif minimum de l'agence") @RequestParam Integer effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByAgenceEffectifGreaterThanEqual(effectif));
    }

    // Atelier 11 - Question 12 : Retourner la liste des marques distinctes
    @Operation(summary = "Lister toutes les marques de véhicules")
    @GetMapping("/marques")
    public List<String> findDistinctMarques() {
        return vehiculeService.findDistinctMarques();
    }

    // Atelier 11 - Question 13 : Véhicules dont le tarif journalier est > moyenne, triés du plus grand au plus petit
    @Operation(summary = "Lister les véhicules avec tarif supérieur à la moyenne")
    @GetMapping("/above-average-tarif")
    public List<VehiculeDTO> findByTarifJournalierGreaterThanAverageOrderByTarifJournalierDesc() {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifJournalierGreaterThanAverageOrderByTarifJournalierDesc());
    }

    // Atelier 11 - Question 16 : Ajouter un véhicule par défaut avec la date en cours dans l'immatriculation
    @Operation(summary = "Créer un véhicule par défaut")
    @PostMapping("/default")
    public VehiculeDTO createDefaultVehicule() {
        return vehiculeMapper.toDto(vehiculeService.createDefaultVehicule());
    }
}
