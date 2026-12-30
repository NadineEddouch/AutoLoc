package tn.esprit.autoloc.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

public abstract class AbstractAgenceServiceImpl implements IAgenceService {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final IAgenceRepository repository;
    protected final AgenceMapper agenceMapper;

    protected AbstractAgenceServiceImpl(IAgenceRepository repository, AgenceMapper agenceMapper) {
        this.repository = repository;
        this.agenceMapper = agenceMapper;
    }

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

    @Override
    public Agence findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable", id.toString()));
    }

    @Override
    public List<Agence> findAll() {
        return (List<Agence>) repository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        Agence persisted = findById(id);
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Agence invalide");
        }
        persisted.setNom(agence.getNom());
        persisted.setVille(agence.getVille());
        persisted.setAdresse(agence.getAdresse());
        persisted.setTelephone(agence.getTelephone());
        persisted.setVehicules(agence.getVehicules());
        return repository.save(persisted);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Agence introuvable", id.toString());
        }
        repository.deleteById(id);
    }

    @Override
    public abstract boolean hasVehicules(Long id);

    @Override
    public abstract Agence ajouterEmployes(Long agenceId, List<Employe> nouveauxEmployes);

    @Override
    public String simuler(Long agenceId, int nombreJours, VehiculeOffre offre) {
        Agence agence = findById(agenceId);
        IAgenceReporter rapportGenerator = AgenceReporterFactory.createReport(this);
        rapportGenerator.putHeader("Agence: " + agence.getNom() + ", Ville: " + agence.getVille());
        rapportGenerator.putTarif("Offre: " + offre);
        rapportGenerator.putEffectif("Effectif: " + agence.getEffectif());
        return rapportGenerator.getString();
    }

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

    @Override
    public List<Agence> findByAdresseContaining(String adresse) {
        return repository.findByAdresseContaining(adresse);
    }

    @Override
    public List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount() {
        return repository.findAgencesWithVehiculeCount();
    }

    @Override
    public List<AgenceDTO> findAgencesWithEmployeCount() {
        List<AgenceEmployeCountDTO> projections = repository.findAgencesWithEmployeCount();
        return agenceMapper.toDtoListFromProjection(projections);
    }

    @ReportBehavior(type = ReportType.STRING)
    @Override
    public void checkEffectif() {
        IAgenceReporter rapportGenerator = AgenceReporterFactory.createReport(this);
        rapportGenerator.putHeader(getCheckEffectifHeader());

        List<AgenceDTO> agences = findAgencesWithEmployeCount();

        for (AgenceDTO agence : agences) {
            if (agence.getEffectif() == null) {
                rapportGenerator.putEffectif("Agence " + agence.getNom() + " : effectif non défini");
            } else if (!agence.getEffectif().equals(agence.getNbEmployes())) {
                rapportGenerator.putEffectif("Agence " + agence.getNom() + " : incohérence détectée - effectif=" + agence.getEffectif() + ", nbEmployes=" + agence.getNbEmployes());
            }
        }

        logger.info(rapportGenerator.getString());
    }

    protected String getCheckEffectifHeader() {
        return "Verification de l'effectif en cours ...";
    }
}
