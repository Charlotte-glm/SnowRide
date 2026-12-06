
package snowride.modele.algo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du flot maximal et de la détection des goulots (nouveau besoin client).
 * Capacités : R1 = 2000, R2 = 1200, R3 = 600, R4 = 1500 skieurs/h.
 */
class FlotMaximalTest {

    private DomaineSkiable domaine;
    private Point village;
    private Point chalets;
    private Point col;
    private Point sommet;

    @BeforeEach
    void setUp() throws DonneesInvalidesException, ElementIntrouvableException {
        domaine = DomaineExemple.creer();
        village = domaine.getPoint("V");
        chalets = domaine.getPoint("C");
        col = domaine.getPoint("L");
        sommet = domaine.getPoint("S");
    }

    /** @return les identifiants des remontées de la coupe minimale, triés */
    private static List<String> ids(List<Remontee> remontees) {
        return remontees.stream().map(Remontee::getId).sorted().toList();
    }

    @Test
    @DisplayName("Village -> Sommet : 1200 skieurs/h, goulot R2")
    void villageSommet() {
        FlotMaximal flot = new FlotMaximal(domaine, village, sommet);
        assertEquals(1200L, flot.getValeur());
        assertEquals(List.of("R2"), ids(flot.getCoupeMinimale()));
    }

    @Test
    @DisplayName("Village -> Col : 1800 skieurs/h, goulots R2 et R3")
    void villageCol() {
        FlotMaximal flot = new FlotMaximal(domaine, village, col);
        assertEquals(1800L, flot.getValeur());
        assertEquals(List.of("R2", "R3"), ids(flot.getCoupeMinimale()));
    }

    @Test
    @DisplayName("Augmenter R2 à 2400 : le flot passe à 2000 et le goulot devient R1")
    void strategieAugmenterR2() throws ElementIntrouvableException {
        ((Remontee) domaine.getInstallation("R2")).setCapacite(2400);
        FlotMaximal flot = new FlotMaximal(domaine, village, sommet);
        assertEquals(2000L, flot.getValeur());
        assertEquals(List.of("R1"), ids(flot.getCoupeMinimale()));
    }

    @Test
    @DisplayName("Le goulot est saturé à 100 %")
    void saturation() throws ElementIntrouvableException {
        FlotMaximal flot = new FlotMaximal(domaine, village, sommet);
        Remontee r2 = (Remontee) domaine.getInstallation("R2");
        assertEquals(1.0, flot.getTauxSaturation(r2), 1e-9);
    }

    @Test
    @DisplayName("R2 fermée : plus aucun skieur ne peut atteindre le Sommet")
    void remonteeFermee() throws ElementIntrouvableException {
        domaine.getInstallation("R2").fermer();
        assertEquals(0L, new FlotMaximal(domaine, village, sommet).getValeur());
    }

    @Test
    @DisplayName("Sommet -> Village : flot illimité (que des pistes)")
    void illimite() {
        assertTrue(new FlotMaximal(domaine, sommet, village).estIllimite());
    }

    @Test
    @DisplayName("Source = puits : refusé (cas limite)")
    void sourceEgalePuits() {
        assertThrows(IllegalArgumentException.class,
                () -> new FlotMaximal(domaine, village, village));
    }

    // TS-07 : coupe minimale composée de R1 et R4
    @Test
    @DisplayName("Village -> Chalets : 3500 skieurs/h, goulots R1 et R4")
    void villageChalets() {
        FlotMaximal flot = new FlotMaximal(domaine, village, chalets);

        assertEquals(3500L, flot.getValeur());
        assertEquals(
                List.of("R1", "R4"),
                ids(flot.getCoupeMinimale())
        );
    }

    // TS-08 : ajout d'une remontée parallèle R3bis
    @Test
    @DisplayName("Ajouter R3bis : flot de 2400 skieurs/h et trois goulots")
    void ajouterRemonteeParalleleR3()
            throws ElementIntrouvableException, DonneesInvalidesException {

        Remontee r3 = (Remontee) domaine.getInstallation("R3");

        DomaineSkiable scenario =
                AnalyseCapacite.simuler(domaine, r3, 600, true);

        Point villageScenario = scenario.getPoint("V");
        Point colScenario = scenario.getPoint("L");

        FlotMaximal flot =
                new FlotMaximal(scenario, villageScenario, colScenario);

        assertEquals(2400L, flot.getValeur());
        assertEquals(
                List.of("R2", "R3", "R3bis"),
                ids(flot.getCoupeMinimale())
        );
    }
}
