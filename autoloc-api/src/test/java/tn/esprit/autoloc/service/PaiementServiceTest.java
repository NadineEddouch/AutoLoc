package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PaiementServiceTest {

    @Autowired
    private IPaiementService paiementService;

    @Test
    void testFindAll() {
        assertNotNull(paiementService.findAll());
    }

    @Test
    void testFindByIdNonExistent() {
        // IPaiementService est read-only, on teste que findById lève une exception pour un ID inexistant
        assertThrows(Exception.class, () -> paiementService.findById(999999L));
    }

    @Test
    void testFindById() {
        var paiements = paiementService.findAll();
        if (!paiements.isEmpty()) {
            tn.esprit.autoloc.domain.Paiement first = paiements.get(0);
            tn.esprit.autoloc.domain.Paiement found = paiementService.findById(first.getIdPaiement());
            assertNotNull(found);
            assertEquals(first.getIdPaiement(), found.getIdPaiement());
        }
    }
}
