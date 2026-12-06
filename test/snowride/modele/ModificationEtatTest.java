
package snowride.modele;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModificationEtatTest {

    private DomaineSkiable domaine;

    @BeforeEach
    void setUp() throws DonneesInvalidesException {
        domaine = DomaineExemple.creer();
    }

    // Réouverture de R1

    @Test
    @DisplayName("Rouvrir R1 le remet une seule fois dans les installations ouvertes")
    void rouvrirR1() throws ElementIntrouvableException {
        Remontee r1 = (Remontee) domaine.getInstallation("R1");

        r1.fermer();
        r1.ouvrir();

        List<Installation> ouvertes = domaine.getInstallationsParEtat(true);
        List<Installation> fermees = domaine.getInstallationsParEtat(false);

        assertTrue(ouvertes.contains(r1));
        assertFalse(fermees.contains(r1));

        long occurrences = ouvertes.stream()
                .filter(i -> i.getId().equals("R1"))
                .count();

        assertEquals(1, occurrences);
        assertEquals(11, ouvertes.size());
    }

    // Fermeture de P8 et de ses deux tronçons

    @Test
    @DisplayName("Fermer P8 ferme ses deux tronçons")
    void fermerP8FermeSesDeuxTroncons()
            throws DonneesInvalidesException, ElementIntrouvableException {

        Piste p8 = ajouterPisteP8();

        TronconPiste troncon1 = (TronconPiste) domaine.getLiaison("P8-1");
        TronconPiste troncon2 = (TronconPiste) domaine.getLiaison("P8-2");

        p8.fermer();

        assertFalse(troncon1.estOuverte());
        assertFalse(troncon2.estOuverte());

        List<Installation> fermees = domaine.getInstallationsParEtat(false);

        assertTrue(fermees.contains(p8));

        long occurrences = fermees.stream()
                .filter(i -> i.getId().equals("P8"))
                .count();

        assertEquals(1, occurrences);
    }

    // Vérification de l'indépendance de P6

    @Test
    @DisplayName("Fermer P8 ne ferme pas le tronçon P6-1")
    void fermerP8NeFermePasP6()
            throws DonneesInvalidesException, ElementIntrouvableException {

        Piste p8 = ajouterPisteP8();

        TronconPiste p6 = (TronconPiste) domaine.getLiaison("P6-1");
        TronconPiste p8_1 = (TronconPiste) domaine.getLiaison("P8-1");
        TronconPiste p8_2 = (TronconPiste) domaine.getLiaison("P8-2");

        p8.fermer();

        assertFalse(p8_1.estOuverte());
        assertFalse(p8_2.estOuverte());
        assertTrue(p6.estOuverte());
    }

    // Réouverture de P8

    @Test
    @DisplayName("Rouvrir P8 rouvre ses deux tronçons")
    void rouvrirP8RouvreSesDeuxTroncons()
            throws DonneesInvalidesException, ElementIntrouvableException {

        Piste p8 = ajouterPisteP8();

        TronconPiste troncon1 = (TronconPiste) domaine.getLiaison("P8-1");
        TronconPiste troncon2 = (TronconPiste) domaine.getLiaison("P8-2");

        p8.fermer();
        p8.ouvrir();

        assertTrue(troncon1.estOuverte());
        assertTrue(troncon2.estOuverte());

        assertSame(p8, troncon1.getPiste());
        assertSame(p8, troncon2.getPiste());
    }

    // Conservation des caractéristiques de R1

    @Test
    @DisplayName("La fermeture de R1 ne modifie pas ses caractéristiques")
    void fermetureR1ConserveSesCaracteristiques()
            throws ElementIntrouvableException {

        Remontee r1 = (Remontee) domaine.getInstallation("R1");

        // Avant la fermeture
        assertEquals(1800, r1.getLongueur());
        assertEquals(8, r1.getDuree());
        assertEquals(2000, r1.getCapacite());

        // Pendant la fermeture
        r1.fermer();

        assertEquals(1800, r1.getLongueur());
        assertEquals(8, r1.getDuree());
        assertEquals(2000, r1.getCapacite());

        // Après la réouverture
        r1.ouvrir();

        assertEquals(1800, r1.getLongueur());
        assertEquals(8, r1.getDuree());
        assertEquals(2000, r1.getCapacite());
    }

    // Création de P8 avec ses deux tronçons

    private Piste ajouterPisteP8()
            throws DonneesInvalidesException, ElementIntrouvableException {

        Point sommet = domaine.getPoint("S");
        Point col = domaine.getPoint("L");
        Point village = domaine.getPoint("V");

        Piste p8 = new Piste("P8", "Nouvelle piste", Niveau.ROUGE);
        domaine.ajouterPiste(p8);

        TronconPiste troncon1 =
                new TronconPiste("P8-1", p8, sommet, col, 1000, 4);

        TronconPiste troncon2 =
                new TronconPiste("P8-2", p8, col, village, 1500, 6);

        domaine.ajouterLiaison(troncon1);
        domaine.ajouterLiaison(troncon2);

        return p8;
    }
}
