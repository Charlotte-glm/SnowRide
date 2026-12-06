
package snowride.controleur;

import org.junit.jupiter.api.Test;

import snowride.donnees.ChargementDomaine;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.Point;
import snowride.vue.MenuConsole;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class TestsIntegrationTest {

    private static final Path DOSSIER_EXEMPLE =
            Path.of("domaines", "Domaine d'exemple");

    private static final Path DOSSIER_FERMETURE_CRITIQUE =
            Path.of("essais", "fermeture_critique");

    private ControleurStation creerControleurExemple()
            throws Exception {

        ControleurStation station =
                new ControleurStation(DomaineExemple.creer());

        station.chargerDomaine("Domaine d'exemple", false);

        return station;
    }

    // TI-01 : chargement du domaine CSV et recherche d'itinéraire
    @Test
    void chargementEtRechercheItineraire() throws Exception {
        ControleurStation station = creerControleurExemple();

        var itineraire = station.trajetRapide("S", "V");
        String resultat = itineraire.toString();

        assertTrue(resultat.contains("P4"));
        assertTrue(resultat.contains("P1"));
        assertTrue(resultat.contains("9"));
    }

    // TI-02 : chargement du domaine CSV et simulation d'une fermeture
    @Test
    void chargementEtSimulationFermeture() throws Exception {
        ControleurStation station = creerControleurExemple();

        Set<String> pointsPerdus = station.simulerFermeture("V", "R1")
                .stream()
                .map(Point::getId)
                .collect(Collectors.toSet());

        assertTrue(pointsPerdus.contains("P"));
        assertTrue(pointsPerdus.contains("S"));
        assertEquals(2, pointsPerdus.size());
    }

    // TI-03 : sauvegarde et rechargement d'une fermeture
    @Test
    void fermetureConserveeApresSauvegardeEtRechargement()
            throws Exception {

        Path fichierEtat = DOSSIER_EXEMPLE.resolve("etat.csv");
        boolean fichierExistant = Files.exists(fichierEtat);

        Path sauvegardeTemporaire =
                Files.createTempFile("etat-snowride", ".csv");

        if (fichierExistant) {
            Files.copy(fichierEtat, sauvegardeTemporaire,
                    StandardCopyOption.REPLACE_EXISTING);
        }

        try {
            ControleurStation station = creerControleurExemple();

            station.modifierEtat("R2", false);
            station.sauvegarderEtat();

            ControleurStation stationRechargee = creerControleurExemple();

            assertTrue(stationRechargee.installationsFermees().stream()
                    .anyMatch(installation ->
                            installation.getId().equals("R2")));

            assertThrows(AucunItineraireException.class,
                    () -> stationRechargee.trajetRapide("V", "S"));

        } finally {
            if (fichierExistant) {
                Files.copy(sauvegardeTemporaire, fichierEtat,
                        StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.deleteIfExists(fichierEtat);
            }

            Files.deleteIfExists(sauvegardeTemporaire);
        }
    }

    // TI-04 : communication entre le contrôleur, le modèle et la vue
    @Test
    void rechercheAfficheeDansLaVueAvecSaisiesSimulees()
            throws Exception {

        ControleurStation station = creerControleurExemple();

        String saisies = "7\nS\nV\n1\n\n\n\n0\n";

        ByteArrayInputStream entree =
                new ByteArrayInputStream(saisies.getBytes());

        ByteArrayOutputStream sortie =
                new ByteArrayOutputStream();

        PrintStream ancienneSortie = System.out;
        var ancienneEntree = System.in;

        try {
            System.setIn(entree);
            System.setOut(new PrintStream(sortie));

            MenuConsole vue = new MenuConsole(station);
            vue.lancer();

        } finally {
            System.setIn(ancienneEntree);
            System.setOut(ancienneSortie);
        }

        String affichage = sortie.toString();

        assertTrue(affichage.contains("P4"));
        assertTrue(affichage.contains("P1"));
        assertTrue(affichage.contains("9"));
    }

    // TI-05 : le chargement d'un nouveau domaine remplace les anciennes données
    @Test
    void changementDomaineRemplaceLesAnciennesDonnees()
            throws Exception {

        ControleurStation station = creerControleurExemple();

        Set<String> anciensPoints = station.points().stream()
                .map(Point::getId)
                .collect(Collectors.toSet());

        station.chargerDomaine("fermeture_critique", true);

        Set<String> nouveauxPoints = station.points().stream()
                .map(Point::getId)
                .collect(Collectors.toSet());

        var domaineAttendu = ChargementDomaine.charger(
                DOSSIER_FERMETURE_CRITIQUE).domaine();

        assertEquals(
                domaineAttendu.getPoints().size(),
                nouveauxPoints.size()
        );

        assertTrue(Collections.disjoint(anciensPoints, nouveauxPoints));
    }
}
