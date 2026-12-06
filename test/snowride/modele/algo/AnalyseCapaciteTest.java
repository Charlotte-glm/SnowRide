
package snowride.modele.algo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Point;
import snowride.modele.Piste;
import snowride.modele.Remontee;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyseCapaciteTest {

    private DomaineSkiable domaine;
    private Point village;
    private Point sommet;
    private Point col;

    @BeforeEach
    void setUp() throws DonneesInvalidesException, ElementIntrouvableException {
        domaine = DomaineExemple.creer();
        village = domaine.getPoint("V");
        sommet = domaine.getPoint("S");
        col = domaine.getPoint("L");
    }

    private AnalyseCapacite.Charge charge(
            AnalyseCapacite.Bilan bilan, String id) {
        return bilan.charges().stream()
                .filter(c -> c.id().equals(id))
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("Calculer la charge des remontées pour plusieurs groupes")
    void calculerCharges() {
        List<AnalyseCapacite.GroupeSkieurs> groupes = List.of(
                new AnalyseCapacite.GroupeSkieurs(village, sommet, 1000),
                new AnalyseCapacite.GroupeSkieurs(village, col, 700)
        );

        AnalyseCapacite.Bilan bilan =
                AnalyseCapacite.calculerCharges(domaine, groupes);

        assertEquals(1000L, charge(bilan, "R1").skieurs());
        assertEquals(1000L, charge(bilan, "R2").skieurs());
        assertEquals(700L, charge(bilan, "R3").skieurs());
        assertEquals(700L, charge(bilan, "R4").skieurs());
        assertTrue(bilan.groupesSansItineraire().isEmpty());

        // TS-09 : vérifier les pourcentages de capacité utilisés
        assertEquals(50.0, charge(bilan, "R1").pourcentage(), 0.01);
        assertEquals(83.33, charge(bilan, "R2").pourcentage(), 0.01);
        assertEquals(116.67, charge(bilan, "R3").pourcentage(), 0.01);
        assertEquals(46.67, charge(bilan, "R4").pourcentage(), 0.01);
    }

    @Test
    @DisplayName("Signaler un groupe sans itinéraire possible")
    void groupeSansItineraire() throws DonneesInvalidesException {
        Point isole = new Point("Z", "Point isolé", 2500);
        domaine.ajouterPoint(isole);

        AnalyseCapacite.GroupeSkieurs groupe =
                new AnalyseCapacite.GroupeSkieurs(isole, village, 500);

        AnalyseCapacite.Bilan bilan =
                AnalyseCapacite.calculerCharges(domaine, List.of(groupe));

        assertEquals(1, bilan.groupesSansItineraire().size());
        assertEquals(groupe, bilan.groupesSansItineraire().get(0));
    }

    @Test
    @DisplayName("Calculer le pourcentage de capacité utilisé")
    void pourcentageCharge() {
        AnalyseCapacite.Charge charge =
                new AnalyseCapacite.Charge("R1", "Télécabine", true, 1000, 2000);

        assertEquals(50.0, charge.pourcentage(), 1e-9);
    }

    @Test
    @DisplayName("Modifier la capacité d'une remontée dans une simulation")
    void modifierCapacite() throws ElementIntrouvableException, DonneesInvalidesException {
        Remontee r2 = (Remontee) domaine.getInstallation("R2");

        DomaineSkiable scenario =
                AnalyseCapacite.simuler(domaine, r2, 2400, false);

        Remontee r2Scenario =
                (Remontee) scenario.getInstallation("R2");

        assertEquals(2400, r2Scenario.getCapacite());
        assertEquals(1200, r2.getCapacite());
    }

    @Test
    @DisplayName("Ajouter une remontée parallèle")
    void ajouterRemonteeParallele()
            throws ElementIntrouvableException, DonneesInvalidesException {
        Remontee r2 = (Remontee) domaine.getInstallation("R2");

        DomaineSkiable scenario =
                AnalyseCapacite.simuler(domaine, r2, 800, true);

        Remontee parallele =
                (Remontee) scenario.getInstallation("R2bis");

        assertEquals(800, parallele.getCapacite());
        assertEquals(5, scenario.getRemontees().size());
        assertEquals(1200,
                ((Remontee) scenario.getInstallation("R2")).getCapacite());
        assertEquals(4, domaine.getRemontees().size());
    }

    @Test
    @DisplayName("Préserver les fermetures dans le domaine simulé")
    void conserverFermetures()
            throws ElementIntrouvableException, DonneesInvalidesException {
        domaine.getInstallation("R1").fermer();
        domaine.getInstallation("P4").fermer();

        Remontee r2 = (Remontee) domaine.getInstallation("R2");

        DomaineSkiable scenario =
                AnalyseCapacite.simuler(domaine, r2, 2400, false);

        assertFalse(scenario.getInstallation("R1").estOuverte());
        assertFalse(scenario.getInstallation("P4").estOuverte());

        assertTrue(domaine.getInstallation("R2").estOuverte());
        assertFalse(domaine.getInstallation("R1").estOuverte());

        Piste p4 = (Piste) scenario.getInstallation("P4");
        assertFalse(p4.estOuverte());
    }

    @Test
    @DisplayName("Refuser une capacité nulle ou négative")
    void capaciteInvalide() throws ElementIntrouvableException {
        Remontee r2 = (Remontee) domaine.getInstallation("R2");

        assertThrows(IllegalArgumentException.class,
                () -> AnalyseCapacite.simuler(domaine, r2, 0, false));

        assertThrows(IllegalArgumentException.class,
                () -> AnalyseCapacite.simuler(domaine, r2, -500, false));
    }

    // TS-10 : augmenter la capacité de R3 à 1200 skieurs/h
    @Test
    @DisplayName("Augmenter la capacité de R3 réduit son taux d'utilisation à 58 %")
    void augmenterCapaciteR3()
            throws ElementIntrouvableException, DonneesInvalidesException {

        Remontee r3 = (Remontee) domaine.getInstallation("R3");

        DomaineSkiable scenario =
                AnalyseCapacite.simuler(domaine, r3, 1200, false);

        List<AnalyseCapacite.GroupeSkieurs> groupes = List.of(
                new AnalyseCapacite.GroupeSkieurs(
                        scenario.getPoint("V"),
                        scenario.getPoint("S"),
                        1000
                ),
                new AnalyseCapacite.GroupeSkieurs(
                        scenario.getPoint("V"),
                        scenario.getPoint("L"),
                        700
                )
        );

        AnalyseCapacite.Bilan bilan =
                AnalyseCapacite.calculerCharges(scenario, groupes);

        assertEquals(700L, charge(bilan, "R3").skieurs());
        assertEquals(1200,
                ((Remontee) scenario.getInstallation("R3")).getCapacite());
        assertEquals(58.33, charge(bilan, "R3").pourcentage(), 0.01);

        // Vérifier que le domaine initial n'a pas été modifié
        assertEquals(600, r3.getCapacite());
    }
}
