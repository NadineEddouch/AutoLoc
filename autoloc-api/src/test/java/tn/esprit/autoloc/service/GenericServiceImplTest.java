package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class GenericServiceImplTest {

    @Autowired
    private IEquipementRepository equipementRepository;

    @Test
    void testGenericCreateWithId() {
        GenericServiceImpl<Equipement, Long, IEquipementRepository> service = new GenericServiceImpl<Equipement, Long, IEquipementRepository>(equipementRepository) {
            @Override
            protected String getEntityName() {
                return "Equipement";
            }

            @Override
            protected Long getId(Equipement entity) {
                return entity.getIdEquipement();
            }

            @Override
            protected void setFields(Equipement source, Equipement target) {
                target.setLibelle(source.getLibelle());
            }
        };

        Equipement equipement = new Equipement();
        equipement.setIdEquipement(999L);
        equipement.setLibelle("Test");

        assertThrows(IllegalArgumentException.class, () -> service.create(equipement));
    }

    @Test
    void testGenericCreateInvalid() {
        GenericServiceImpl<Equipement, Long, IEquipementRepository> service = new GenericServiceImpl<Equipement, Long, IEquipementRepository>(equipementRepository) {
            @Override
            protected String getEntityName() {
                return "Equipement";
            }

            @Override
            protected Long getId(Equipement entity) {
                return entity.getIdEquipement();
            }

            @Override
            protected void setFields(Equipement source, Equipement target) {
                target.setLibelle(source.getLibelle());
            }

            @Override
            public boolean check(Equipement entity, boolean isNew) {
                return false;
            }
        };

        Equipement equipement = new Equipement();
        equipement.setLibelle("Test");

        assertThrows(IllegalArgumentException.class, () -> service.create(equipement));
    }

    @Test
    void testGenericFindByIdNotFound() {
        GenericServiceImpl<Equipement, Long, IEquipementRepository> service = new GenericServiceImpl<Equipement, Long, IEquipementRepository>(equipementRepository) {
            @Override
            protected String getEntityName() {
                return "Equipement";
            }

            @Override
            protected Long getId(Equipement entity) {
                return entity.getIdEquipement();
            }

            @Override
            protected void setFields(Equipement source, Equipement target) {
                target.setLibelle(source.getLibelle());
            }
        };

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99999L));
    }

    @Test
    void testGenericUpdateInvalid() {
        GenericServiceImpl<Equipement, Long, IEquipementRepository> service = new GenericServiceImpl<Equipement, Long, IEquipementRepository>(equipementRepository) {
            @Override
            protected String getEntityName() {
                return "Equipement";
            }

            @Override
            protected Long getId(Equipement entity) {
                return entity.getIdEquipement();
            }

            @Override
            protected void setFields(Equipement source, Equipement target) {
                target.setLibelle(source.getLibelle());
            }

            @Override
            public boolean check(Equipement entity, boolean isNew) {
                return false;
            }
        };

        Equipement equipement = new Equipement();
        equipement.setLibelle("Test Update " + UUID.randomUUID().toString().substring(0, 5));
        Equipement created = equipementRepository.save(equipement);
        Long id = created.getIdEquipement();

        assertThrows(IllegalArgumentException.class, () -> service.update(id, equipement));
    }

    @Test
    void testGenericDeleteByIdNotFound() {
        GenericServiceImpl<Equipement, Long, IEquipementRepository> service = new GenericServiceImpl<Equipement, Long, IEquipementRepository>(equipementRepository) {
            @Override
            protected String getEntityName() {
                return "Equipement";
            }

            @Override
            protected Long getId(Equipement entity) {
                return entity.getIdEquipement();
            }

            @Override
            protected void setFields(Equipement source, Equipement target) {
                target.setLibelle(source.getLibelle());
            }
        };

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99999L));
    }
}
