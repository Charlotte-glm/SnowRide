
package snowride.donnees;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.DomaineSkiable;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ChargementDomaineTest {

    @TempDir
    Path dossierTemporaire;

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
}
