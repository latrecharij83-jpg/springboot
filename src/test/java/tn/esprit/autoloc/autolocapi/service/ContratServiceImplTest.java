package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private IContratRepository repository;

    @InjectMocks
    private ContratServiceImpl service;

    private Contrat valide() {
        return Contrat.builder().dateSignature(LocalDate.of(2025, 1, 1))
                .montantTotal(BigDecimal.TEN).valide(true).build();
    }

    @Test
    void create_ok() {
        Contrat c = valide();
        when(repository.save(c)).thenReturn(c);

        assertSame(c, service.create(c));
    }

    @Test
    void create_invalide_leveException() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Contrat()));
    }

    @Test
    void check_chaqueChampObligatoire() {
        assertTrue(service.check(valide(), true));
        assertFalse(service.check(Contrat.builder().montantTotal(BigDecimal.TEN).valide(true).build(), true));
        assertFalse(service.check(Contrat.builder().dateSignature(LocalDate.now()).valide(true).build(), true));
        assertFalse(service.check(Contrat.builder().dateSignature(LocalDate.now()).montantTotal(BigDecimal.ONE).build(), true));
    }

    @Test
    void update_ok() {
        Contrat existing = valide();
        existing.setId(1L);
        Contrat input = Contrat.builder().dateSignature(LocalDate.of(2026, 5, 5))
                .montantTotal(BigDecimal.valueOf(99)).valide(false).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Contrat result = service.update(1L, input);

        assertEquals(BigDecimal.valueOf(99), result.getMontantTotal());
        assertFalse(result.getValide());
    }
}