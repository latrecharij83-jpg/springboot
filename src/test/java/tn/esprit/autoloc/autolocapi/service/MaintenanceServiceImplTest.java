package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Maintenance;
import tn.esprit.autoloc.autolocapi.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceImplTest {

    @Mock
    private IMaintenanceRepository repository;

    @InjectMocks
    private MaintenanceServiceImpl service;

    @Test
    void create_ok() {
        Maintenance m = Maintenance.builder().dateDebut(LocalDate.of(2025, 1, 1)).build();
        when(repository.save(m)).thenReturn(m);

        assertSame(m, service.create(m));
    }

    @Test
    void create_invalide_leveException() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Maintenance()));
    }

    @Test
    void update_ok() {
        Maintenance existing = Maintenance.builder().id(1L).dateDebut(LocalDate.of(2025, 1, 1)).build();
        Maintenance input = Maintenance.builder().dateDebut(LocalDate.of(2026, 2, 2)).description("Vidange").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Maintenance result = service.update(1L, input);

        assertEquals("Vidange", result.getDescription());
        assertEquals(LocalDate.of(2026, 2, 2), result.getDateDebut());
    }
}