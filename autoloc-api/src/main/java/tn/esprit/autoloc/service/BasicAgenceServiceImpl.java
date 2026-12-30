package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceMapper;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;

import java.util.List;

@Service
public class BasicAgenceServiceImpl extends AbstractAgenceServiceImpl {

    public BasicAgenceServiceImpl(IAgenceRepository repository, AgenceMapper agenceMapper) {
        super(repository, agenceMapper);
    }

    @Override
    public String simuler(Long agenceId, int nombreJours, VehiculeOffre offre) {
        return super.simuler(agenceId, nombreJours, offre);
    }

    @Override
    public Agence findByNom(String nom) {
        return super.findByNom(nom);
    }

    @Override
    public List<Agence> findByAdresseContaining(String adresse) {
        return super.findByAdresseContaining(adresse);
    }

    @Override
    public List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount() {
        return super.findAgencesWithVehiculeCount();
    }

    @Override
    public List<AgenceDTO> findAgencesWithEmployeCount() {
        return super.findAgencesWithEmployeCount();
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
        return repository.findAll();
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
    public boolean hasVehicules(Long id) {
        return false;
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(Long agenceId, List<Employe> nouveauxEmployes) {
        Agence agence = findById(agenceId);
        for (Employe employe : nouveauxEmployes) {
            employe.setAgence(agence);
        }
        agence.setEffectif(agence.getEmployes().size());
        return repository.save(agence);
    }

    @Override
    protected String getCheckEffectifHeader() {
        return "Contrôle de l'effectif des agences";
    }
}
