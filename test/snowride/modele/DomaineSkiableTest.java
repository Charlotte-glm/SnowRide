package snowride.modele;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires du graphe (DomaineSkiable) : construction, accès aux
 * éléments et refus des données incohérentes.
 */
class DomaineSkiableTest {

    private DomaineSkiable domaine;

    @BeforeEach
    void setUp() throws DonneesInvalidesException {
        domaine = DomaineExemple.creer(); // domaine neuf avant chaque test
    }

    @Test
    @DisplayName("Le domaine d'exemple contient 5 points, 7 pistes, 4 remontées et 11 arcs")
    void construction() {
        assertEquals(5, domaine.getNbPoints());
        assertEquals(7, domaine.getPistes().size());
        assertEquals(4, domaine.getRemontees().size());
        assertEquals(11, domaine.getNbLiaisons()); // 7 tronçons + 4 remontées
    }

    @Test
    @DisplayName("Les listes d'adjacence sont correctes : depuis le Village partent R1 et R4")
    void successeurs() throws ElementIntrouvableException {
        List<Liaison> succ = domaine.getSuccesseurs(domaine.getPoint("V"));
        assertEquals(2, succ.size());
        assertEquals("R1", succ.get(0).getId());
        assertEquals("R4", succ.get(1).getId());
    }

    @Test
    @DisplayName("Un identifiant inconnu lève ElementIntrouvableException")
    void pointInconnu() {
        assertThrows(ElementIntrouvableException.class, () -> domaine.getPoint("X"));
        assertThrows(ElementIntrouvableException.class, () -> domaine.getInstallation("P99"));
    }

    @Test
    @DisplayName("Un point en double est refusé")
    void pointEnDouble() {
        assertThrows(DonneesInvalidesException.class,
                () -> domaine.ajouterPoint(new Point("V", "Autre village", 1000)));
    }

    @Test
    @DisplayName("Une liaison vers un point qui n'est pas dans le domaine est refusée")
    void pointHorsDomaine() throws ElementIntrouvableException {
        Point etranger = new Point("Z", "Ailleurs", 3000);
        Point village = domaine.getPoint("V");
        assertThrows(DonneesInvalidesException.class, () -> domaine.ajouterLiaison(
                new Remontee("R9", "Télésiège fantôme", village, etranger, TypeRemontee.TELESIEGE, 1000, 5, 1000)));
    }

    @Test
    @DisplayName("Un tronçon dont la piste n'a pas été ajoutée est refusé")
    void tronconSansPiste() throws ElementIntrouvableException {
        Piste inconnue = new Piste("P99", "Piste inconnue", Niveau.VERTE);
        Point sommet = domaine.getPoint("S");
        Point village = domaine.getPoint("V");
        assertThrows(DonneesInvalidesException.class,
                () -> domaine.ajouterLiaison(new TronconPiste("P99-1", inconnue, sommet, village, 3000, 10)));
    }

    @Test
    @DisplayName("Une piste et une remontée ne peuvent pas avoir le même identifiant")
    void identifiantPartage() {
        assertThrows(DonneesInvalidesException.class,
                () -> domaine.ajouterPiste(new Piste("R1", "Piste mal nommée", Niveau.BLEUE)));
    }

    @Test
    @DisplayName("Liste des installations ouvertes et fermées après fermeture de R1")
    void installationsParEtat() throws ElementIntrouvableException {
        domaine.getInstallation("R1").fermer();
        assertEquals(10, domaine.getInstallationsParEtat(true).size());
        assertEquals(1, domaine.getInstallationsParEtat(false).size());
        assertTrue(domaine.getInstallationsParEtat(false).contains(domaine.getInstallation("R1")));
        assertFalse(domaine.getInstallationsParEtat(true).contains(domaine.getInstallation("R1")));
    }
}
