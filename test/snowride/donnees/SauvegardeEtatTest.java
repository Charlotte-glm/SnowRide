
package snowride.donnees;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Remontee;
import snowride.modele.Piste;
import snowride.modele.Point;
import snowride.modele.TronconPiste;
import snowride.modele.Niveau;
import snowride.modele.Equipement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SauvegardeEtatTest {

    @TempDir
    Path dossier;

    private DomaineSkiable domaine;

    @BeforeEach
    void setUp() throws IOException, DonneesInvalidesException {
        preparerFichiers();
        domaine = ChargementDomaine.charger(dossier).domaine();
    }

    private void preparerFichiers() throws IOException {
        Files.writeString(dossier.resolve("points.csv"), """
                identifiant;nom;altitude
                B;Bas;1000
                H;Haut;2000
                """, StandardCharsets.UTF_8);

        Files.writeString(dossier.resolve("pistes.csv"), """
                identifiant;nom;niveau
                P1;Piste test;ROUGE
                """, StandardCharsets.UTF_8);

        Files.writeString(dossier.resolve("liaisons.csv"), """
                identifiant;nature;depart;arrivee;longueur;duree;piste;ordre;nom;type;capaciteHoraire
                R1;REMONTEE;B;H;1000;5;;;Télésiège;TELESIEGE;2000
                P1-1;TRONCON;H;B;1000;5;P1;1;;;
                """, StandardCharsets.UTF_8);

        Files.writeString(dossier.resolve("equipements.csv"), """
                identifiant;nom;categorie;point
                E1;Restaurant;RESTAURANT;B
                """, StandardCharsets.UTF_8);

        Files.writeString(dossier.resolve("etat.csv"), """
                identifiant;etat
                R1;OUVERT
                P1;OUVERT
                E1;OUVERT
                """, StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Créer le fichier de sauvegarde etat.csv")
    void creerFichierEtat() throws IOException {
        Path fichier = SauvegardeEtat.enregistrer(domaine, dossier);

        assertEquals(dossier.resolve("etat.csv"), fichier);
        assertTrue(Files.exists(fichier));
    }

    @Test
    @DisplayName("Enregistrer les fermetures des installations")
    void enregistrerFermetures() throws IOException, ElementIntrouvableException {
        domaine.getInstallation("R1").fermer();
        domaine.getInstallation("P1").fermer();

        Path fichier = SauvegardeEtat.enregistrer(domaine, dossier);
        List<String> lignes = Files.readAllLines(fichier);

        assertTrue(lignes.contains("R1;FERME"));
        assertTrue(lignes.contains("P1;FERME"));
        assertTrue(lignes.contains("E1;OUVERT"));
    }

    @Test
    @DisplayName("Conserver les fermetures après rechargement")
    void rechargerFermetures()
            throws IOException, ElementIntrouvableException, DonneesInvalidesException {

        domaine.getInstallation("R1").fermer();
        domaine.getInstallation("P1").fermer();

        SauvegardeEtat.enregistrer(domaine, dossier);

        DomaineSkiable recharge =
                ChargementDomaine.charger(dossier).domaine();

        assertFalse(recharge.getInstallation("R1").estOuverte());
        assertFalse(recharge.getInstallation("P1").estOuverte());

        assertTrue(recharge.getEquipements().stream()
                .filter(e -> e.getId().equals("E1"))
                .findFirst()
                .orElseThrow()
                .estDisponible());
    }

    @Test
    @DisplayName("Remplacer une fermeture enregistrée par une réouverture")
    void remplacerSauvegarde()
            throws IOException, ElementIntrouvableException, DonneesInvalidesException {

        domaine.getInstallation("R1").fermer();
        SauvegardeEtat.enregistrer(domaine, dossier);

        domaine.getInstallation("R1").ouvrir();
        SauvegardeEtat.enregistrer(domaine, dossier);

        DomaineSkiable recharge =
                ChargementDomaine.charger(dossier).domaine();

        assertTrue(recharge.getInstallation("R1").estOuverte());

        List<String> lignes =
                Files.readAllLines(dossier.resolve("etat.csv"));

        assertTrue(lignes.contains("R1;OUVERT"));
        assertFalse(lignes.contains("R1;FERME"));
    }

    @Test
    @DisplayName("Conserver la capacité horaire après rechargement")
    void conserverCapacite()
            throws IOException, ElementIntrouvableException, DonneesInvalidesException {

        Remontee r1 = (Remontee) domaine.getInstallation("R1");
        r1.fermer();

        SauvegardeEtat.enregistrer(domaine, dossier);

        DomaineSkiable recharge =
                ChargementDomaine.charger(dossier).domaine();

        Remontee r1Recharge =
                (Remontee) recharge.getInstallation("R1");

        assertFalse(r1Recharge.estOuverte());
        assertEquals(2000, r1Recharge.getCapacite());
    }

    @Test
    @DisplayName("Recharger un domaine dont toutes les installations sont ouvertes")
    void rechargerToutesInstallationsOuvertes()
            throws IOException, DonneesInvalidesException {

        SauvegardeEtat.enregistrer(domaine, dossier);

        DomaineSkiable recharge =
                ChargementDomaine.charger(dossier).domaine();

        assertEquals(2, recharge.getInstallationsParEtat(true).size());
        assertEquals(0, recharge.getInstallationsParEtat(false).size());
    }

    @Test
    @DisplayName("Fermer uniquement R1 et conserver les autres installations ouvertes")
    void fermerUniquementR1()
            throws IOException, ElementIntrouvableException, DonneesInvalidesException {

        domaine.getInstallation("R1").fermer();

        SauvegardeEtat.enregistrer(domaine, dossier);

        DomaineSkiable recharge =
                ChargementDomaine.charger(dossier).domaine();

        assertFalse(recharge.getInstallation("R1").estOuverte());
        assertTrue(recharge.getInstallation("P1").estOuverte());
        assertEquals(1, recharge.getInstallationsParEtat(false).size());
        assertEquals(1, recharge.getInstallationsParEtat(true).size());
    }

    @Test
    @DisplayName("Enregistrer la fermeture d'une piste sans enregistrer ses tronçons")
    void enregistrerFermeturePiste()
            throws IOException, DonneesInvalidesException, ElementIntrouvableException {

        Point bas = domaine.getPoint("B");
        Point haut = domaine.getPoint("H");

        Piste p8 = new Piste("P8", "Nouvelle piste", Niveau.ROUGE);
        domaine.ajouterPiste(p8);

        TronconPiste troncon1 =
                new TronconPiste("P8-1", p8, haut, bas, 1000, 4);

        domaine.ajouterLiaison(troncon1);

        p8.fermer();

        SauvegardeEtat.enregistrer(domaine, dossier);

        List<String> lignes =
                Files.readAllLines(dossier.resolve("etat.csv"));

        assertTrue(lignes.contains("P8;FERME"));
        assertFalse(lignes.stream().anyMatch(l -> l.startsWith("P8-1;")));
    }

    @Test
    @DisplayName("Conserver la fermeture d'un équipement après rechargement")
    void conserverFermetureEquipement()
            throws IOException, DonneesInvalidesException {

        Equipement equipement = domaine.getEquipements().stream()
                .filter(e -> e.getId().equals("E1"))
                .findFirst()
                .orElseThrow();

        equipement.setDisponible(false);

        SauvegardeEtat.enregistrer(domaine, dossier);

        DomaineSkiable recharge =
                ChargementDomaine.charger(dossier).domaine();

        Equipement equipementRecharge = recharge.getEquipements().stream()
                .filter(e -> e.getId().equals("E1"))
                .findFirst()
                .orElseThrow();

        assertFalse(equipementRecharge.estDisponible());
    }

    @Test
    @DisplayName("Ne modifier que le fichier etat.csv lors de la sauvegarde")
    void neModifierQueEtatCsv()
            throws IOException, ElementIntrouvableException {

        List<String> fichiers = List.of(
                "points.csv", "pistes.csv", "liaisons.csv", "equipements.csv"
        );

        List<String> contenusAvant = fichiers.stream()
                .map(nom -> {
                    try {
                        return Files.readString(dossier.resolve(nom));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();

        domaine.getInstallation("R1").fermer();
        SauvegardeEtat.enregistrer(domaine, dossier);

        for (int i = 0; i < fichiers.size(); i++) {
            assertEquals(
                    contenusAvant.get(i),
                    Files.readString(dossier.resolve(fichiers.get(i)))
            );
        }
    }
}
