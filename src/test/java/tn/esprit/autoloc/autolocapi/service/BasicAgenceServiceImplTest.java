package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.calcul.VehiculeOffre;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @InjectMocks
    private BasicAgenceServiceImpl service;

    private Agence valide() {
        return Agence.builder().nom("Agence Tunis").telephone("12345678").build();
    }

    @Test
    void create_ok() {
        Agence a = valide();
        when(repository.save(a)).thenReturn(a);

        assertSame(a, service.create(a));
    }

    @Test
    void create_idNonNull_leveException() {
        Agence a = valide();
        a.setId(1L);

        assertThrows(IllegalArgumentException.class, () -> service.create(a));
    }

    @Test
    void create_invalide_leveException() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Agence()));
    }

    @Test
    void findById_ok() {
        Agence a = valide();
        when(repository.findById(1L)).thenReturn(Optional.of(a));

        assertSame(a, service.findById(1L));
    }

    @Test
    void findById_inexistant_leveException() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAll_ok() {
        when(repository.findAll()).thenReturn(List.of(valide()));

        assertEquals(1, service.findAll().size());
    }

    @Test
    void update_ok() {
        Agence existing = valide();
        existing.setId(1L);
        Agence input = Agence.builder().nom("Nouveau").ville("Sfax").adresse("Rue 1").telephone("87654321").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Agence result = service.update(1L, input);

        assertEquals("Nouveau", result.getNom());
        assertEquals("Sfax", result.getVille());
        assertEquals("87654321", result.getTelephone());
    }

    @Test
    void update_invalide_leveException() {
        when(repository.findById(1L)).thenReturn(Optional.of(valide()));

        assertThrows(IllegalArgumentException.class, () -> service.update(1L, new Agence()));
    }

    @Test
    void deleteById_ok() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteById_inexistant_leveException() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(1L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void methodesNonImplementees_levent_UnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> service.hasVehicles(1L));
        assertThrows(UnsupportedOperationException.class,
                () -> service.simuler(1L, 3, VehiculeOffre.STANDARD));
        assertThrows(UnsupportedOperationException.class,
                () -> service.ajouterEmployes(1L, List.of()));
    }
}