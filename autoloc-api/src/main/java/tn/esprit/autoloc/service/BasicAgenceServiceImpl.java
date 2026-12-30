package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceMapper;

import java.util.List;

@Service
public class BasicAgenceServiceImpl extends AbstractAgenceServiceImpl {

    public BasicAgenceServiceImpl(IAgenceRepository repository, AgenceMapper agenceMapper) {
        super(repository, agenceMapper);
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
