package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.web.dto.AgenceMapper;

import java.util.List;

// Chap 5: Question 17 - AgenceServiceImpl basé sur GenericServiceImpl
// Atelier 10 - Question 11 : Renommer les types génériques pour SonarQube
@Service
@Primary
public class AgenceServiceImpl extends AbstractAgenceServiceImpl implements IAgenceService {

    // Chap 6 : question 25 - injection de VehiculeRepository pour désaffecter les véhicules
    private final VehiculeRepository vehiculeRepository;
    // Chap 9: Question 12 - injection de IEmployeService pour insérer les employés
    private final IGenericService<Employe, Long> employeService;

    public AgenceServiceImpl(IAgenceRepository repository, VehiculeRepository vehiculeRepository, IGenericService<Employe, Long> employeService, AgenceMapper agenceMapper) {
        super(repository, agenceMapper);
        this.vehiculeRepository = vehiculeRepository;
        this.employeService = employeService;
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
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicules() != null && !agence.getVehicules().isEmpty();
    }

    // Chap 6 : question 25 - désaffecter les véhicules avant de supprimer l'agence
    @Override
    public void deleteById(Long id) {
        List<Vehicule> vehicules = vehiculeRepository.findByAgenceIdAgence(id);
        for (Vehicule vehicule : vehicules) {
            vehicule.setAgence(null);
            vehiculeRepository.save(vehicule);
        }
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Agence introuvable", id.toString());
        }
        repository.deleteById(id);
    }

    // Chap 9: Question 12 - méthode pour ajouter une liste d'employés à une agence
    // Chap 9: Question 17 - ajout de @Transactional pour garantir l'atomicité
    @Override
    @Transactional
    public Agence ajouterEmployes(Long agenceId, List<Employe> nouveauxEmployes) {
        Agence agence = findById(agenceId);
        for (Employe employe : nouveauxEmployes) {
            employe.setAgence(agence);
            employeService.create(employe);
        }
        agence.setEffectif(agence.getEmployes().size());
        return repository.save(agence);
    }

    // Atelier 12-13 - Question 6 : Exécution toutes les 15 secondes
    @Override
    @Scheduled(fixedRate = 15000)
    public void checkEffectif() {
        super.checkEffectif();
    }

    @Override
    protected String getCheckEffectifHeader() {
        return "Verification de l'effectif en cours ...";
    }
}
