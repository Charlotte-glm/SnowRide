
package snowride.donnees;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.DomaineSkiable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChargementDomaineTest {

    @TempDir
    Path dossierTemporaire;

    private Path copierDomaineExemple(String nom) throws IOException {
        Path source = Path.of("domaines", "Domaine d'exemple");
        Path destination = dossierTemporaire.resolve(nom);

        Files.createDirectories(destination);

        try (var fichiers = Files.list(source)) {
            for (Path fichier : fichiers.toList()) {
                Files.copy(
                        fichier,
                        destination.resolve(fichier.getFileName()),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        }

        return destination;
    }

    private void modifierCapaciteR3(Path dossier, String capacite)
            throws IOException {

        Path fichier = dossier.resolve("liaisons.csv");
        List<String> lignes = Files.readAllLines(fichier);

        for (int i = 0; i < lignes.size(); i++) {
            if (lignes.get(i).startsWith("R3;")) {
                String[] colonnes = lignes.get(i).split(";", -1);
                colonnes[10] = capacite;
                lignes.set(i, String.join(";", colonnes));
                break;
            }
        }

        Files.write(fichier, lignes);
    }

    @Test
    @DisplayName("Le domaine d'exemple est correctement chargé")
    void chargerDomaineExemple() throws DonneesInvalidesException {

        Path dossier = Path.of("domaines", "Domaine d'exemple");

        ChargementDomaine.DomaineCharge resultat =
                ChargementDomaine.charger(dossier);

        DomaineSkiable domaine = resultat.domaine();

        assertEquals(5, domaine.getNbPoints());
        assertEquals(7, domaine.getPistes().size());
        assertEquals(4, domaine.getRemontees().size());
        assertEquals(11, domaine.getNbLiaisons());
        assertEquals(3, domaine.getEquipements().size());
    }

    @Test
    @DisplayName("Les groupes de skieurs sont chargés depuis flux.csv")
    void chargerGroupesSkieurs() throws DonneesInvalidesException {

        Path dossier = Path.of("domaines", "Domaine d'exemple");

        ChargementDomaine.DomaineCharge resultat =
                ChargementDomaine.charger(dossier);

        assertEquals(2, resultat.groupes().size());
        assertEquals(1000, resultat.groupes().get(0).nombre());
        assertEquals(700, resultat.groupes().get(1).nombre());
    }

    @Test
    @DisplayName("Un dossier sans fichiers CSV est refusé")
    void fichierManquant() {

        assertThrows(DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossierTemporaire));
    }

    @Test
    @DisplayName("Une durée négative est refusée")
    void dureeNegative() {

        Path dossier = Path.of("essais", "erreurs_duree_negative");

        assertThrows(DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossier));
    }

    @Test
    @DisplayName("Un identifiant de point en double est refusé")
    void identifiantDouble() {

        Path dossier = Path.of("essais", "erreurs_identifiant_double");

        assertThrows(DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossier));
    }

    @Test
    @DisplayName("Une liaison vers un point inconnu est refusée")
    void pointInconnu() {

        Path dossier = Path.of("essais", "erreurs_point_inconnu");

        assertThrows(DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossier));
    }

    @Test
    @DisplayName("Un tronçon de piste qui monte est refusé")
    void tronconMontant() {

        Path dossier = Path.of("essais", "erreurs_troncon_montant");

        assertThrows(DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossier));
    }

    // TS-11 : une capacité absente ou nulle doit être refusée

    @Test
    @DisplayName("Une capacité de remontée absente est refusée")
    void capaciteAbsente() throws IOException {

        Path dossier = copierDomaineExemple("capacite_absente");
        modifierCapaciteR3(dossier, "");

        DonneesInvalidesException exception = assertThrows(
                DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossier)
        );

        assertTrue(exception.getMessage().contains("R3"));
    }

    @Test
    @DisplayName("Une capacité de remontée égale à zéro est refusée")
    void capaciteNulle() throws IOException {

        Path dossier = copierDomaineExemple("capacite_nulle");
        modifierCapaciteR3(dossier, "0");

        DonneesInvalidesException exception = assertThrows(
                DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossier)
        );

        assertTrue(exception.getMessage().contains("R3"));
    }

    // TS-12 : un flux vers un point inconnu doit être refusé

    @Test
    @DisplayName("Un flux vers un point inconnu est refusé")
    void fluxVersPointInconnu() throws IOException {

        Path dossier = copierDomaineExemple("flux_point_inconnu");

        Files.writeString(
                dossier.resolve("flux.csv"),
                "depart;arrivee;nombre\nV;Z;500\n"
        );

        DonneesInvalidesException exception = assertThrows(
                DonneesInvalidesException.class,
                () -> ChargementDomaine.charger(dossier)
        );

        assertTrue(exception.getMessage().contains("Z"));
    }

    // TS-13 : un fichier flux.csv vide ou absent ne doit fournir aucun groupe

    @Test
    @DisplayName("Un fichier flux.csv vide est accepté")
    void fluxVide() throws IOException, DonneesInvalidesException {

        Path dossier = copierDomaineExemple("flux_vide");

        Files.writeString(dossier.resolve("flux.csv"), "");

        ChargementDomaine.DomaineCharge resultat =
                ChargementDomaine.charger(dossier);

        assertTrue(resultat.groupes().isEmpty());
    }

    @Test
    @DisplayName("Un fichier flux.csv absent est accepté")
    void fluxAbsent() throws IOException, DonneesInvalidesException {

        Path dossier = copierDomaineExemple("flux_absent");

        Files.delete(dossier.resolve("flux.csv"));

        ChargementDomaine.DomaineCharge resultat =
                ChargementDomaine.charger(dossier);

        assertTrue(resultat.groupes().isEmpty());
    }
}
