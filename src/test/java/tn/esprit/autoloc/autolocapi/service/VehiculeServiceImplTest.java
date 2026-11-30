package tn.esprit.autoloc.autolocapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.calcul.IOffreStrategy;
import tn.esprit.autoloc.autolocapi.calcul.OffreLongueDuree;
import tn.esprit.autoloc.autolocapi.calcul.OffreStandard;
import tn.esprit.autoloc.autolocapi.calcul.OffreWeekend;
import tn.esprit.autoloc.autolocapi.calcul.VehiculeOffre;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @Mock
    private IAgenceRepository agenceRepository;

    private VehiculeServiceImpl service;

    @BeforeEach
    void setUp() {
        Map<String, IOffreStrategy> strategies = Map.of(
                "STANDARD", new OffreStandard(),
                "WEEKEND", new OffreWeekend(),
                "LONGUE_DUREE", new OffreLongueDuree());
        service = new VehiculeServiceImpl(vehiculeRepository, agenceRepository, strategies);
    }

    private Vehicule vehicule(double prix) {
        return Vehicule.builder().id(1L).immatriculation("123TU4567").marque("Kia")
                .prixParJour(BigDecimal.valueOf(prix)).build();
    }

    @Test
    void calculTarif_standard() {
        assertEquals(300.0, service.calculTarif(vehicule(100), 3, VehiculeOffre.STANDARD), 0.001);
    }

    @Test
    void calculTarif_weekend_reduction20() {
        assertEquals(240.0, service.calculTarif(vehicule(100), 3, VehiculeOffre.WEEKEND), 0.001);
    }

    @Test
    void calculTarif_longueDuree_sansReductionSupplementaire() {
        // 100 * 0.75 * 10 = 750 (< 2000)
        assertEquals(750.0, service.calculTarif(vehicule(100), 10, VehiculeOffre.LONGUE_DUREE), 0.001);
    }

    @Test
    void calculTarif_longueDuree_avecReductionSupplementaire5() {
        // 100 * 0.75 * 30 = 2250 (> 2000) puis -5% = 2137.5
        assertEquals(2137.5, service.calculTarif(vehicule(100), 30, VehiculeOffre.LONGUE_DUREE), 0.001);
    }

    @Test
    void check_immatriculationEtMarqueObligatoires() {
        assertTrue(service.check(vehicule(50), true));
        assertFalse(service.check(new Vehicule(), true));
    }

    @Test
    void create_ok() {
        Vehicule v = vehicule(50);
        v.setId(null);
        when(vehiculeRepository.save(v)).thenReturn(v);

        assertSame(v, service.create(v));
    }

    @Test
    void update_copieTousLesChamps() {
        Vehicule existing = vehicule(50);
        Vehicule input = Vehicule.builder().immatriculation("999TU1").marque("Fiat").modele("Panda")
                .annee(2022).couleur("Rouge").kilometrage(1000).prixParJour(BigDecimal.valueOf(70)).build();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vehiculeRepository.save(existing)).thenReturn(existing);

        Vehicule result = service.update(1L, input);

        assertEquals("Fiat", result.getMarque());
        assertEquals("Panda", result.getModele());
        assertEquals(BigDecimal.valueOf(70), result.getPrixParJour());
    }

    @Test
    void desaffecter_metAgenceANull() {
        Vehicule v = vehicule(50);
        v.setAgence(new Agence());
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));
        when(vehiculeRepository.save(v)).thenReturn(v);

        assertNull(service.desaffecter(1L).getAgence());
    }

    @Test
    void affecterAgence_ok() {
        Vehicule v = vehicule(50);
        Agence a = Agence.builder().id(2L).build();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(a));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(i -> i.getArgument(0));

        assertSame(a, service.affecterAgence(1L, 2L).getAgence());
    }

    @Test
    void affecterAgence_agenceInexistante_leveException() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule(50)));
        when(agenceRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.affecterAgence(1L, 2L));
    }

    @Test
    void affecterEquipement_retourneNull() {
        assertNull(service.affecterEquipement(1L, 1L));
    }
}