package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;

import java.util.List;

// Chap 5: Question 20
public interface IContratService extends IGenericService<Contrat, Long> {
    // Atelier 11 - Question 17 : Contrats dont la date de signature est dans l'année en cours
    List<Contrat> findByDateSignatureCurrentYear();
}
