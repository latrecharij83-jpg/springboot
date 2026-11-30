package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.calcul.VehiculeOffre;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.domain.Employe;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.io.RapportFactory;
import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @Mock
    private IVehiculeService vehiculeService;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RapportFactory rapportFactory;

    @Mock
    private IEmployeService employeService;

    @InjectMocks
    private AgenceServiceImpl service;

    @Test
    void check_nomEtTelephoneObligatoires() {
        assertTrue(service.check(Agence.builder().nom("A").telephone("12345678").build(), true));
        assertFalse(service.check(new Agence(), true));
    }

    @Test
    void hasVehicles_leveException() {
        assertThrows(UnsupportedOperationException.class, () -> service.hasVehicles(1L));
    }

    @Test
    void update_copieLesChamps() {
        Agence existing = Agence.builder().id(1L).nom("Old").telephone("11111111").build();
        Agence input = Agence.builder().nom("New").ville("Tunis").adresse("Rue 2").telephone("22222222").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Agence result = service.update(1L, input);

        assertEquals("New", result.getNom());
        assertEquals("Tunis", result.getVille());
        assertEquals("Rue 2", result.getAdresse());
    }

    @Test
    void simuler_additionneLesTarifsDesVehicules() {
        Vehicule v1 = Vehicule.builder().prixParJour(BigDecimal.valueOf(100)).build();
        Vehicule v2 = Vehicule.builder().prixParJour(BigDecimal.valueOf(100)).build();
        Agence agence = Agence.builder().id(1L).vehicules(Set.of(v1, v2)).build();
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        when(vehiculeService.calculTarif(any(Vehicule.class), eq(3), eq(VehiculeOffre.STANDARD)))
                .thenReturn(100.0);
        when(rapportFactory.getRapport().generer(eq(agence), eq(200.0))).thenReturn("RAPPORT");

        String result = service.simuler(1L, 3, VehiculeOffre.STANDARD);

        assertEquals("RAPPORT", result);
        verify(vehiculeService, times(2)).calculTarif(any(Vehicule.class), eq(3), eq(VehiculeOffre.STANDARD));
    }

    @Test
    void simuler_sansVehicules_totalZero() {
        Agence agence = Agence.builder().id(1L).vehicules(null).build();
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        when(rapportFactory.getRapport().generer(eq(agence), eq(0.0))).thenReturn("VIDE");

        assertEquals("VIDE", service.simuler(1L, 3, VehiculeOffre.WEEKEND));
        verifyNoInteractions(vehiculeService);
    }

    @Test
    void ajouterEmployes_creeLesEmployesEtMetAJourLEffectif() {
        Agence agence = Agence.builder().id(1L).build();
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        when(repository.save(agence)).thenReturn(agence);

        Agence result = service.ajouterEmployes(1L, List.of(new Employe(), new Employe()));

        assertEquals(2, result.getEffectif());
        verify(employeService, times(2)).create(any(Employe.class));
    }
}