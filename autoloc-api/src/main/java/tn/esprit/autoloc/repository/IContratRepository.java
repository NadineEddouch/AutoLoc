package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Contrat;

import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    // Atelier 11 - Question 17 : Contrats dont la date de signature est dans l'année en cours
    @Query("SELECT c FROM Contrat c WHERE YEAR(c.dateSignature) = YEAR(CURRENT_DATE)")
    List<Contrat> findByDateSignatureCurrentYear();
}
