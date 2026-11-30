package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.IClientRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private IClientRepository repository;

    @InjectMocks
    private ClientServiceImpl service;

    private Client valide() {
        return Client.builder().nom("Ali").email("ali@mail.tn").build();
    }

    @Test
    void create_ok() {
        Client c = valide();
        when(repository.save(c)).thenReturn(c);

        assertSame(c, service.create(c));
    }

    @Test
    void create_idNonNull_leveException() {
        Client c = valide();
        c.setId(1L);

        assertThrows(IllegalArgumentException.class, () -> service.create(c));
        verify(repository, never()).save(any(Client.class));
    }

    @Test
    void create_champsInvalides_leveException() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Client()));
    }

    @Test
    void findById_ok() {
        Client c = valide();
        when(repository.findById(1L)).thenReturn(Optional.of(c));

        assertSame(c, service.findById(1L));
    }

    @Test
    void findById_inexistant_leveResourceNotFound() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }

    @Test
    void findAll_retourneLaListe() {
        when(repository.findAll()).thenReturn(List.of(valide(), valide()));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void update_ok_copieLesChamps() {
        Client existing = Client.builder().id(1L).nom("Old").email("old@mail.tn").build();
        Client input = Client.builder().nom("New").prenom("P").email("new@mail.tn").telephone("123").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Client result = service.update(1L, input);

        assertEquals("New", result.getNom());
        assertEquals("P", result.getPrenom());
        assertEquals("new@mail.tn", result.getEmail());
        assertEquals("123", result.getTelephone());
    }

    @Test
    void update_champsInvalides_leveException() {
        when(repository.findById(1L)).thenReturn(Optional.of(valide()));

        assertThrows(IllegalArgumentException.class, () -> service.update(1L, new Client()));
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
}