package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.web.dto.AgenceMapper;

import java.util.List;

@Service
@Primary
public class AgenceServiceImpl extends AbstractAgenceServiceImpl {

    private final VehiculeRepository vehiculeRepository;
    private final IGenericService<Employe, Long> employeService;

    public AgenceServiceImpl(IAgenceRepository repository, VehiculeRepository vehiculeRepository, IGenericService<Employe, Long> employeService, AgenceMapper agenceMapper) {
        super(repository, agenceMapper);
        this.vehiculeRepository = vehiculeRepository;
        this.employeService = employeService;
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicules() != null && !agence.getVehicules().isEmpty();
    }

    @Override
    public void deleteById(Long id) {
        List<Vehicule> vehicules = vehiculeRepository.findByAgenceIdAgence(id);
        for (Vehicule vehicule : vehicules) {
            vehicule.setAgence(null);
            vehiculeRepository.save(vehicule);
        }
        super.deleteById(id);
    }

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

    @Override
    @Scheduled(fixedRate = 15000)
    public void checkEffectif() {
        super.checkEffectif();
    }
}
