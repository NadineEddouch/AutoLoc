package tn.esprit.autoloc.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    public abstract boolean check(Agence agence, boolean isNew);

    @Override
    public abstract Agence create(Agence agence);

    @Override
    public abstract Agence findById(Long id);

    @Override
    public abstract List<Agence> findAll();

    @Override
    public abstract Agence update(Long id, Agence agence);

    @Override
    public abstract void deleteById(Long id);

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
