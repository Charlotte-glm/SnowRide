package snowride.modele.algo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Installation;
import snowride.modele.Point;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de l'étude des fermetures (parcours en largeur).
 */
class AccessibiliteTest {

    private DomaineSkiable domaine;
    private Point village;

    @BeforeEach
    void setUp() throws DonneesInvalidesException, ElementIntrouvableException {
        domaine = DomaineExemple.creer();
        village = domaine.getPoint("V");
    }

    @Test
    @DisplayName("Tout est ouvert : les 5 points sont accessibles depuis le Village")
    void toutAccessible() {
        assertEquals(5, Accessibilite.pointsAccessibles(domaine, village).size());
    }

    @Test
    @DisplayName("Fermer R1 rend le Plateau et le Sommet inaccessibles (exemple du rendu 3)")
    void fermetureR1() throws ElementIntrouvableException {
        Set<Point> perdus = Accessibilite.pointsPerdus(domaine, village, domaine.getInstallation("R1"));
        assertEquals(Set.of(domaine.getPoint("P"), domaine.getPoint("S")), perdus);
    }

    @Test
    @DisplayName("Fermer P7 ne coupe aucun point (il existe d'autres chemins)")
    void fermetureP7() throws ElementIntrouvableException {
        assertTrue(Accessibilite.pointsPerdus(domaine, village, domaine.getInstallation("P7")).isEmpty());
    }

    @Test
    @DisplayName("La simulation ne ferme rien dans le domaine")
    void simulationSansEffet() throws ElementIntrouvableException {
        Installation r1 = domaine.getInstallation("R1");
        Accessibilite.pointsPerdus(domaine, village, r1);
        assertTrue(r1.estOuverte());
    }

    @Test
    @DisplayName("Après une vraie fermeture de R2, le Sommet n'est plus accessible")
    void vraieFermeture() throws ElementIntrouvableException {
        domaine.getInstallation("R2").fermer();
        Set<Point> accessibles = Accessibilite.pointsAccessibles(domaine, village);
        assertFalse(accessibles.contains(domaine.getPoint("S")));
        assertEquals(4, accessibles.size());
    }
}
