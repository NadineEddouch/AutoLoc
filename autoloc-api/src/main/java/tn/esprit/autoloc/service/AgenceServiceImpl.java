package tn.esprit.autoloc.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.NonUniqueResultException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceEmployeCountDTO;
import tn.esprit.autoloc.web.dto.AgenceMapper;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;

import java.util.List;

// Chap 5: Question 17 - AgenceServiceImpl basé sur GenericServiceImpl
// Atelier 10 - Question 11 : Renommer les types génériques pour SonarQube
@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long, IAgenceRepository> implements IAgenceService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    // Chap 6 : question 25 - injection de VehiculeRepository pour désaffecter les véhicules
    private final VehiculeRepository vehiculeRepository;
    // Chap 9: Question 12 - injection de IEmployeService pour insérer les employés
    private final IGenericService<Employe, Long> employeService;
    // Atelier 12-13 - Question 9 : injection du mapper pour convertir les projections
    private final AgenceMapper agenceMapper;

    public AgenceServiceImpl(IAgenceRepository repository, VehiculeRepository vehiculeRepository, IGenericService<Employe, Long> employeService, AgenceMapper agenceMapper) {
        super(repository);
        this.vehiculeRepository = vehiculeRepository;
        this.employeService = employeService;
        this.agenceMapper = agenceMapper;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence entity) {
        return entity.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
        target.setVehicules(source.getVehicules());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return Utils.isNotEmpty(agence.getNom()) && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicules() != null && !agence.getVehicules().isEmpty();
    }

    // Chap 6 : question 25 - désaffecter les véhicules avant de supprimer l'agence
    @Override
    public void deleteById(Long id) {
        // Récupérer les véhicules de l'agence
        List<Vehicule> vehicules = vehiculeRepository.findByAgenceIdAgence(id);
        // Désaffecter l'agence de chaque véhicule
        for (Vehicule vehicule : vehicules) {
            vehicule.setAgence(null);
            vehiculeRepository.save(vehicule);
        }
        // Supprimer l'agence
        super.deleteById(id);
    }

    // Chap 8: Question 14 - méthode simuler utilisant la Factory et le Decorator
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
        // 1. Récupérer l'agence
        Agence agence = findById(agenceId);

        // 2. Insérer les nouveaux employés en utilisant le service des employés
        for (Employe employe : nouveauxEmployes) {
            employe.setAgence(agence);
            employeService.create(employe);
        }

        // 3. Mettre à jour le champ effectif avec la taille de la liste des employés
        agence.setEffectif(agence.getEmployes().size());

        // 4. Sauvegarder l'agence mise à jour
        return repository.save(agence);
    }

    // Atelier 11 - Question 4 : Recherche par nom exact avec gestion des exceptions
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
    // Atelier 12-13 - Question 6 : Exécution toutes les 15 secondes
    // Atelier 12-13 - Question 10 : Implémentation complète avec vérification des incohérences
    @Override
    @ReportBehavior(type = ReportType.STRING)
    @Scheduled(fixedRate = 15000)
    public void checkEffectif() {
        IAgenceReporter rapportGenerator = AgenceReporterFactory.createReport(this);
        rapportGenerator.putHeader("Verification de l'effectif en cours ...");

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
