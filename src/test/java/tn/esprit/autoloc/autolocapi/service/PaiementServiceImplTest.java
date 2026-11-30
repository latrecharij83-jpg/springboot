package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Paiement;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.IPaiementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaiementServiceImplTest {

    @Mock
    private IPaiementRepository repository;

    @InjectMocks
    private PaiementServiceImpl service;

    @Test
    void findById_ok() {
        Paiement p = new Paiement();
        when(repository.findById(1L)).thenReturn(Optional.of(p));

        assertSame(p, service.findById(1L));
    }

    @Test
    void findById_inexistant_leveException() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(5L));
    }

    @Test
    void findAll_ok() {
        when(repository.findAll()).thenReturn(List.of(new Paiement()));

        assertEquals(1, service.findAll().size());
    }
}