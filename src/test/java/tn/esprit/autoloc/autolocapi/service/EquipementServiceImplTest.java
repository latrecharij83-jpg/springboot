package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.repository.IEquipementRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipementServiceImplTest {

    @Mock
    private IEquipementRepository repository;

    @InjectMocks
    private EquipementServiceImpl service;

    @Test
    void create_ok() {
        Equipement e = Equipement.builder().libelle("GPS").build();
        when(repository.save(e)).thenReturn(e);

        assertSame(e, service.create(e));
    }

    @Test
    void create_invalide_leveException() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Equipement()));
    }

    @Test
    void update_ok() {
        Equipement existing = Equipement.builder().id(1L).libelle("Old").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Equipement result = service.update(1L, Equipement.builder().libelle("Siège bébé").build());

        assertEquals("Siège bébé", result.getLibelle());
    }
}