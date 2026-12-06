
package snowride;

import org.junit.jupiter.api.Test;
import snowride.controleur.ControleurStation;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.AucunItineraireException;
import snowride.modele.DomaineSkiable;
import snowride.modele.algo.FlotMaximal;

import static org.junit.jupiter.api.Assertions.*;

class RechercheApresModificationTest {

    @Test
    void fermetureP4RecalculeItineraire() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        String avant = station.trajetRapide("S", "V").toString();

        assertTrue(avant.contains("P4-1"));
        assertTrue(avant.contains("P1-1"));
        assertTrue(avant.contains("9"));

        station.modifierEtat("P4", false);

        String apres = station.trajetRapide("S", "V").toString();

        assertTrue(apres.contains("P5-1"));
        assertTrue(apres.contains("P1-1"));
        assertTrue(apres.contains("11"));
        assertFalse(apres.contains("P4-1"));
    }

    @Test
    void reouvertureP4RetablitItineraireInitial() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        station.modifierEtat("P4", false);

        station.modifierEtat("P4", true);

        String trajet = station.trajetRapide("S", "V").toString();

        assertTrue(trajet.contains("P4-1"));
        assertTrue(trajet.contains("P1-1"));
        assertTrue(trajet.contains("9"));
    }

    @Test
    void fermeturePuisReouvertureR2ModifieItineraire() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        String avant = station.trajetRapide("V", "S").toString();

        assertTrue(avant.contains("R1"));
        assertTrue(avant.contains("R2"));
        assertTrue(avant.contains("15"));

        station.modifierEtat("R2", false);

        assertThrows(AucunItineraireException.class,
                () -> station.trajetRapide("V", "S"));

        station.modifierEtat("R2", true);

        String apres = station.trajetRapide("V", "S").toString();

        assertTrue(apres.contains("R1"));
        assertTrue(apres.contains("R2"));
        assertTrue(apres.contains("15"));
    }

    @Test
    void fermetureR1EtR4ModifiePointsAccessibles() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        station.modifierEtat("R1", false);
        station.modifierEtat("R4", false);

        var accessiblesAvant = station.pointsAccessibles("V");

        assertEquals(1, accessiblesAvant.size());
        assertTrue(accessiblesAvant.stream()
                .anyMatch(point -> point.getId().equals("V")));

        station.modifierEtat("R4", true);

        var accessiblesApres = station.pointsAccessibles("V");

        assertEquals(3, accessiblesApres.size());
        assertTrue(accessiblesApres.stream()
                .anyMatch(point -> point.getId().equals("V")));
        assertTrue(accessiblesApres.stream()
                .anyMatch(point -> point.getId().equals("C")));
        assertTrue(accessiblesApres.stream()
                .anyMatch(point -> point.getId().equals("L")));
    }

    @Test
    void fermeturePuisReouvertureR2RecalculeFlot() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        FlotMaximal avant = station.flotMaximal("V", "S");
        assertEquals(1200, avant.getValeur());

        station.modifierEtat("R2", false);

        FlotMaximal ferme = station.flotMaximal("V", "S");
        assertEquals(0, ferme.getValeur());

        station.modifierEtat("R2", true);

        FlotMaximal apres = station.flotMaximal("V", "S");
        assertEquals(1200, apres.getValeur());
    }

    @Test
    void augmentationCapaciteR2RecalculeFlotEtGoulot() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        var simulation =
                station.simulerCapacite("V", "S", "R2", 2400, false);

        assertEquals(1200, simulation.flotAvant().getValeur());
        assertEquals(2000, simulation.flotApres().getValeur());

        assertTrue(simulation.flotAvant().getCoupeMinimale()
                .stream().anyMatch(remontee -> remontee.getId().equals("R2")));

        assertTrue(simulation.flotApres().getCoupeMinimale()
                .stream().anyMatch(remontee -> remontee.getId().equals("R1")));
    }
}
