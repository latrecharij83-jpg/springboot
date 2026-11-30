package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private IReservationRepository repository;

    @InjectMocks
    private ReservationServiceImpl service;

    private Reservation valide() {
        return Reservation.builder().dateDebut(LocalDate.of(2025, 1, 1))
                .dateFin(LocalDate.of(2025, 1, 5)).statut("OK").build();
    }

    @Test
    void create_ok() {
        Reservation r = valide();
        when(repository.save(r)).thenReturn(r);

        assertSame(r, service.create(r));
    }

    @Test
    void check_datesObligatoires() {
        assertTrue(service.check(valide(), true));
        assertFalse(service.check(Reservation.builder().dateFin(LocalDate.now()).build(), true));
        assertFalse(service.check(Reservation.builder().dateDebut(LocalDate.now()).build(), true));
    }

    @Test
    void update_ok() {
        Reservation existing = valide();
        existing.setId(1L);
        Reservation input = Reservation.builder().dateDebut(LocalDate.of(2026, 1, 1))
                .dateFin(LocalDate.of(2026, 1, 3)).statut("ANNULEE").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Reservation result = service.update(1L, input);

        assertEquals("ANNULEE", result.getStatut());
    }
}