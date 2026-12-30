package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BasicAgenceServiceImplTest {

    @Autowired
    private BasicAgenceServiceImpl basicAgenceService;

    @Test
    void testCheckValid() {
        Agence agence = new Agence();
        agence.setNom("Agence Valide");
        agence.setTelephone("12345678");
        assertTrue(basicAgenceService.check(agence, true));
    }

    @Test
    void testCheckInvalidNom() {
        Agence agence = new Agence();
        agence.setNom("");
        agence.setTelephone("12345678");
        assertFalse(basicAgenceService.check(agence, true));
    }

    @Test
    void testCheckInvalidTelephone() {
        Agence agence = new Agence();
        agence.setNom("Agence Test");
        agence.setTelephone("");
        assertFalse(basicAgenceService.check(agence, true));
    }

    @Test
    void testCreateValid() {
        Agence agence = new Agence();
        agence.setNom("Agence Create Basic " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Tunis");
        agence.setAdresse("1 Rue Test");
        agence.setTelephone("12345678");
        agence.setEffectif(10);

        Agence created = basicAgenceService.create(agence);
        assertNotNull(created);
        assertNotNull(created.getIdAgence());
        assertEquals(agence.getNom(), created.getNom());
    }

    @Test
    void testCreateWithId() {
        Agence agence = new Agence();
        agence.setIdAgence(999L);
        agence.setNom("Agence With Id");
        agence.setTelephone("12345678");

        assertThrows(IllegalArgumentException.class, () -> basicAgenceService.create(agence));
    }

    @Test
    void testCreateInvalid() {
        Agence agence = new Agence();
        agence.setNom("");
        agence.setTelephone("12345678");

        assertThrows(IllegalArgumentException.class, () -> basicAgenceService.create(agence));
    }

    @Test
    void testFindById() {
        Agence agence = new Agence();
        agence.setNom("Agence Find Basic " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Sfax");
        agence.setAdresse("2 Rue Find");
        agence.setTelephone("87654321");
        agence.setEffectif(5);

        Agence created = basicAgenceService.create(agence);
        Agence found = basicAgenceService.findById(created.getIdAgence());

        assertNotNull(found);
        assertEquals(created.getIdAgence(), found.getIdAgence());
        assertEquals(agence.getNom(), found.getNom());
    }

    @Test
    void testFindByIdNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> basicAgenceService.findById(99999L));
    }

    @Test
    void testFindAll() {
        assertNotNull(basicAgenceService.findAll());
    }

    @Test
    void testUpdate() {
        Agence agence = new Agence();
        agence.setNom("Agence Update Basic " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Bizerte");
        agence.setAdresse("3 Rue Update");
        agence.setTelephone("11111111");
        agence.setEffectif(8);

        Agence created = basicAgenceService.create(agence);
        created.setNom("Agence Updated Basic");

        Agence updated = basicAgenceService.update(created.getIdAgence(), created);
        assertEquals("Agence Updated Basic", updated.getNom());
        assertEquals(8, updated.getEffectif());
    }

    @Test
    void testUpdateInvalid() {
        Agence agence = new Agence();
        agence.setNom("Agence Update Invalid " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Bizerte");
        agence.setAdresse("3 Rue Update");
        agence.setTelephone("11111111");
        agence.setEffectif(8);

        Agence created = basicAgenceService.create(agence);
        created.setNom("");
        Long id = created.getIdAgence();

        assertThrows(IllegalArgumentException.class, () -> basicAgenceService.update(id, created));
    }

    @Test
    void testDeleteById() {
        Agence agence = new Agence();
        agence.setNom("Agence Delete Basic " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Gabes");
        agence.setAdresse("4 Rue Delete");
        agence.setTelephone("22222222");
        agence.setEffectif(3);

        Agence created = basicAgenceService.create(agence);
        Long id = created.getIdAgence();
        basicAgenceService.deleteById(id);

        assertThrows(ResourceNotFoundException.class, () -> basicAgenceService.findById(id));
    }

    @Test
    void testDeleteByIdNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> basicAgenceService.deleteById(99999L));
    }

    @Test
    void testHasVehicules() {
        Agence agence = new Agence();
        agence.setNom("Agence Has Vehicules " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Sidi Bouzid");
        agence.setAdresse("11 Rue Vehicules");
        agence.setTelephone("10101010");
        agence.setEffectif(3);

        Agence created = basicAgenceService.create(agence);
        assertFalse(basicAgenceService.hasVehicules(created.getIdAgence()));
    }

    @Test
    void testSimuler() {
        Agence agence = new Agence();
        agence.setNom("Agence Simuler Basic " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Monastir");
        agence.setAdresse("14 Rue Simuler");
        agence.setTelephone("13131313");
        agence.setEffectif(7);

        Agence created = basicAgenceService.create(agence);

        String result = basicAgenceService.simuler(created.getIdAgence(), 5, tn.esprit.autoloc.calcul.VehiculeOffre.STANDARD);
        assertNotNull(result);
        assertTrue(result.contains("Agence"));
        assertTrue(result.contains("Offre"));
        assertTrue(result.contains("Effectif"));
    }

    @Test
    void testAjouterEmployes() {
        Agence agence = new Agence();
        agence.setNom("Agence Add Employes Basic " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Gafsa");
        agence.setAdresse("15 Rue Employes");
        agence.setTelephone("14141414");
        agence.setEffectif(0);

        Agence created = basicAgenceService.create(agence);

        Employe employe1 = new Employe();
        employe1.setNom("Employe 1");
        employe1.setPrenom("Test");
        employe1.setRole(tn.esprit.autoloc.domain.RoleEmploye.AGENT);

        Employe employe2 = new Employe();
        employe2.setNom("Employe 2");
        employe2.setPrenom("Test");
        employe2.setRole(tn.esprit.autoloc.domain.RoleEmploye.MANAGER);

        List<Employe> employes = List.of(employe1, employe2);

        Agence updated = basicAgenceService.ajouterEmployes(created.getIdAgence(), employes);
        assertNotNull(updated);
    }

    @Test
    void testFindByNom() {
        String nom = "Agence Nom Basic " + UUID.randomUUID().toString().substring(0, 8);
        Agence agence = new Agence();
        agence.setNom(nom);
        agence.setVille("Nabeul");
        agence.setAdresse("9 Rue Nom");
        agence.setTelephone("88888888");
        agence.setEffectif(6);

        basicAgenceService.create(agence);

        Agence found = basicAgenceService.findByNom(nom);
        assertNotNull(found);
        assertEquals(nom, found.getNom());
    }

    @Test
    void testFindByNomNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> basicAgenceService.findByNom("Agence Inexistante Basic"));
    }

    @Test
    void testFindByAdresseContaining() {
        Agence agence = new Agence();
        agence.setNom("Agence Adresse Basic " + UUID.randomUUID().toString().substring(0, 8));
        agence.setVille("Kasserine");
        agence.setAdresse("10 Rue du Commerce");
        agence.setTelephone("99999999");
        agence.setEffectif(9);

        basicAgenceService.create(agence);

        List<Agence> found = basicAgenceService.findByAdresseContaining("Commerce");
        assertNotNull(found);
        assertFalse(found.isEmpty());
        assertTrue(found.stream().anyMatch(a -> a.getAdresse().contains("Commerce")));
    }

    @Test
    void testFindAgencesWithVehiculeCount() {
        var result = basicAgenceService.findAgencesWithVehiculeCount();
        assertNotNull(result);
    }

    @Test
    void testFindAgencesWithEmployeCount() {
        var result = basicAgenceService.findAgencesWithEmployeCount();
        assertNotNull(result);
    }

    @Test
    void testCheckEffectif() {
        basicAgenceService.checkEffectif();
    }
}
