package tn.esprit.autoloc.autolocapi.calcul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OffreStrategiesTest {

    @Test
    void standard_neChangeRien() {
        assertEquals(100.0, new OffreStandard().calculer(100.0), 0.001);
    }

    @Test
    void weekend_reduction20() {
        assertEquals(80.0, new OffreWeekend().calculer(100.0), 0.001);
    }

    @Test
    void longueDuree_reduction25() {
        assertEquals(75.0, new OffreLongueDuree().calculer(100.0), 0.001);
    }

    @Test
    void enum_contientLesTroisOffres() {
        assertEquals(3, VehiculeOffre.values().length);
        assertEquals(VehiculeOffre.WEEKEND, VehiculeOffre.valueOf("WEEKEND"));
    }
}