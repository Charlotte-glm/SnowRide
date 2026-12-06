
package snowride.vue;

import org.junit.jupiter.api.Test;
import snowride.controleur.ControleurStation;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.AucunItineraireException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Piste;
import snowride.modele.Remontee;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CasLimitesTest {

    @Test
    void toutesLesInstallationsFermeesAucuneLiaisonOuverteEtAucunTrajet() throws Exception {
        DomaineSkiable domaine = DomaineExemple.creer();

        domaine.getPistes().forEach(Piste::fermer);
        domaine.getRemontees().forEach(Remontee::fermer);

        assertTrue(domaine.getLiaisonsOuvertes().isEmpty());

        ControleurStation station = new ControleurStation(domaine);

        assertThrows(AucunItineraireException.class,
                () -> station.trajetRapide("V", "S"));
    }

    @Test
    void identifiantInconnuRedemandeUnPointValide() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        ByteArrayInputStream entree = new ByteArrayInputStream(
                "3\nZ\nS\nV\n0\n".getBytes(StandardCharsets.UTF_8)
        );
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        var ancienneEntree = System.in;
        var ancienneSortie = System.out;

        try {
            System.setIn(entree);
            System.setOut(new PrintStream(sortie, true, StandardCharsets.UTF_8));

            new MenuConsole(station).lancer();

        } finally {
            System.setIn(ancienneEntree);
            System.setOut(ancienneSortie);
        }

        String resultat = sortie.toString(StandardCharsets.UTF_8);

        assertTrue(resultat.contains("Point inconnu : Z"));
        assertTrue(resultat.contains("Identifiant du départ : "));
        assertTrue(resultat.contains("Identifiant de l’arrivée : "));
    }

    @Test
    void saisiesInvalidesDansMenuCapaciteReaffichentLeMenu() throws Exception {
        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        ByteArrayInputStream entree = new ByteArrayInputStream(
                "6\n7\nabc\n9\n0\n0\n0\n".getBytes(StandardCharsets.UTF_8)
        );
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        var ancienneEntree = System.in;
        var ancienneSortie = System.out;

        try {
            System.setIn(entree);
            System.setOut(new PrintStream(sortie, true, StandardCharsets.UTF_8));

            new MenuConsole(station).lancer();

        } finally {
            System.setIn(ancienneEntree);
            System.setOut(ancienneSortie);
        }

        String resultat = sortie.toString(StandardCharsets.UTF_8);

        assertTrue(resultat.contains("Choisissez un numéro entre 0 et 4."));
        assertTrue(resultat.contains("Capacités | Domaine d'exemple"));
        assertTrue(resultat.contains("Votre choix : "));
    }
}
