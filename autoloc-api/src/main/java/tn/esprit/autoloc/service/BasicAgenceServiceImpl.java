package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.NonUniqueResultException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceEmployeCountDTO;
import tn.esprit.autoloc.web.dto.AgenceMapper;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;

import java.util.List;
// Chap 5: Question 6
@Service
@RequiredArgsConstructor
public class BasicAgenceServiceImpl implements IAgenceService {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final IAgenceRepository repository;
    // Atelier 12-13 - Question 9 : injection du mapper pour convertir les projections
    private final AgenceMapper agenceMapper;

    // Chap 5: Question 7
    @Override
    public boolean check(Agence agence, boolean isNew) {
        return Utils.isNotEmpty(agence.getNom()) && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    public Agence create(Agence agence) {
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }

        if (!check(agence, true)) {
            throw new IllegalArgumentException("Agence invalide");
        }
        return repository.save(agence);
    }

    // Chap 5: Question 8
    @Override
    public Agence findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : ", id.toString()));
    }



    @Override
    public List<Agence> findAll() {
        return repository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        // Retrieve existing agency (throws if not found)
        Agence persisted = findById(id);

        // Validate incoming data (isNew = false)
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Agence invalide");
        }

        // Update fields
        persisted.setNom(agence.getNom());
        persisted.setVille(agence.getVille());
        persisted.setAdresse(agence.getAdresse());
        persisted.setTelephone(agence.getTelephone());
        persisted.setVehicules(agence.getVehicules());

        // Save and return updated entity
        return repository.save(persisted);
    }

    // Chap 5: Question 10
    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Agence introuvable", id.toString());
        }
        repository.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        return false;
    }

    // Chap 8: Question 14 - méthode simuler utilisant la Factory
    @Override
    public String simuler(Long agenceId, int nombreJours, VehiculeOffre offre) {
        Agence agence = findById(agenceId);
        IAgenceReporter rapportGenerator = AgenceReporterFactory.createReport(this);
        rapportGenerator.putHeader("Agence: " + agence.getNom() + ", Ville: " + agence.getVille());
        rapportGenerator.putTarif("Offre: " + offre);
        rapportGenerator.putEffectif("Effectif: " + agence.getEffectif());
        return rapportGenerator.getString();
    }

    // Chap 9: Question 12 - méthode pour ajouter une liste d'employés à une agence
    // Chap 9: Question 17 - ajout de @Transactional pour garantir l'atomicité
    @Override
    @Transactional
    public Agence ajouterEmployes(Long agenceId, List<Employe> nouveauxEmployes) {
        Agence agence = findById(agenceId);
        for (Employe employe : nouveauxEmployes) {
            employe.setAgence(agence);
            // BasicAgenceServiceImpl n'a pas accès à IEmployeService, donc on utilise le repository
            // Pour simplifier, on laisse cette implémentation vide pour l'instant
        }
        agence.setEffectif(agence.getEmployes().size());
        return repository.save(agence);
    }

    // Atelier 11 - Question 4 : Recherche par nom exact
    @Override
    public Agence findByNom(String nom) {
        try {
            var agences = repository.findByNom(nom);
            if (agences.isEmpty()) {
                throw new ResourceNotFoundException("Agence", "nom", nom);
            }
            return agences.get();
        } catch (org.springframework.dao.IncorrectResultSizeDataAccessException e) {
            throw new NonUniqueResultException("Agence", "nom", nom);
        }
    }

    // Atelier 11 - Question 6 : Recherche par partie d'adresse
    @Override
    public List<Agence> findByAdresseContaining(String adresse) {
        return repository.findByAdresseContaining(adresse);
    }

    // Atelier 11 - Question 15 : Retourner la liste des agences avec leur nombre de véhicules
    @Override
    public List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount() {
        return repository.findAgencesWithVehiculeCount();
    }

    // Atelier 12-13 - Question 9 : Retourner la liste des agences avec leur nombre d'employés
    @Override
    public List<AgenceDTO> findAgencesWithEmployeCount() {
        List<AgenceEmployeCountDTO> projections = repository.findAgencesWithEmployeCount();
        return agenceMapper.toDtoListFromProjection(projections);
    }

    // Atelier 12-13 - Question 4 : Implémentation avec reporting de l'en-tête
    // Atelier 12-13 - Question 10 : Implémentation complète avec vérification des incohérences
    @Override
    @ReportBehavior(type = ReportType.STRING)
    public void checkEffectif() {
        IAgenceReporter rapportGenerator = AgenceReporterFactory.createReport(this);
        rapportGenerator.putHeader("Contrôle de l'effectif des agences");

        // Récupérer toutes les agences avec leur nombre d'employés
        List<AgenceDTO> agences = findAgencesWithEmployeCount();

        // Vérifier les incohérences entre effectif et nbEmployes
        for (AgenceDTO agence : agences) {
            if (agence.getEffectif() == null) {
                rapportGenerator.putEffectif("Agence " + agence.getNom() + " : effectif non défini");
            } else if (!agence.getEffectif().equals(agence.getNbEmployes())) {
                rapportGenerator.putEffectif("Agence " + agence.getNom() + " : incohérence détectée - effectif=" + agence.getEffectif() + ", nbEmployes=" + agence.getNbEmployes());
            }
        }

        logger.info(rapportGenerator.getString());
    }
}
