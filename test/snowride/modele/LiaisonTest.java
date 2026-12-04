package snowride.modele;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.modele.algo.Critere;
import snowride.modele.algo.CriteresRecherche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires des arcs (TronconPiste, Remontee) et des pistes :
 * validations, fermeture d'une piste (H3), poids et contraintes de l'usager.
 */
class LiaisonTest {

    private Point bas;
    private Point haut;
    private Piste rouge;
    private TronconPiste troncon;
    private Remontee teleski;

    @BeforeEach
    void setUp() {
        bas = new Point("B", "Bas", 1000);
        haut = new Point("H", "Haut", 2000);
        rouge = new Piste("P1", "Rouge test", Niveau.ROUGE);
        troncon = new TronconPiste("P1-1", rouge, haut, bas, 3000, 10);
        teleski = new Remontee("R1", "Téléski test", bas, haut, TypeRemontee.TELESKI, 1500, 8, 900);
    }

    // ---------------- Validations (données incohérentes) ----------------

    @Test
    @DisplayName("Un tronçon de piste qui monte est refusé")
    void pisteQuiMonte() {
        assertThrows(IllegalArgumentException.class,
                () -> new TronconPiste("P1-2", rouge, bas, haut, 1000, 5));
    }

    @Test
    @DisplayName("Une remontée qui descend est refusée")
    void remonteeQuiDescend() {
        assertThrows(IllegalArgumentException.class,
                () -> new Remontee("R2", "Remontée à l'envers", haut, bas, TypeRemontee.TELESIEGE, 1000, 5, 1000));
    }

    @Test
    @DisplayName("Une longueur, une durée ou une capacité nulle est refusée")
    void valeursNulles() {
        assertThrows(IllegalArgumentException.class,
                () -> new TronconPiste("P1-3", rouge, haut, bas, 0, 5));
        assertThrows(IllegalArgumentException.class,
                () -> new TronconPiste("P1-4", rouge, haut, bas, 1000, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Remontee("R3", "Sans capacité", bas, haut, TypeRemontee.TELESKI, 1000, 5, 0));
        assertThrows(IllegalArgumentException.class, () -> teleski.setCapacite(-10));
    }

    @Test
    @DisplayName("Le dénivelé est calculé à partir des altitudes")
    void denivele() {
        assertEquals(1000, troncon.getDenivele());
        assertEquals(1000, teleski.getDenivele());
    }

    // ---------------- Fermeture d'une piste (H3) ----------------

    @Test
    @DisplayName("Fermer une piste ferme tous ses tronçons (H3)")
    void fermerPisteFermeTroncons() {
        assertTrue(troncon.estOuverte());
        rouge.fermer();
        assertFalse(troncon.estOuverte());
        rouge.ouvrir();
        assertTrue(troncon.estOuverte());
    }

    // ---------------- Poids selon le critère ----------------

    @Test
    @DisplayName("Le poids d'un arc dépend du critère choisi")
    void poids() {
        assertEquals(10.0, troncon.getPoids(Critere.DUREE), 1e-9);
        assertEquals(3000.0, troncon.getPoids(Critere.LONGUEUR), 1e-9);
        assertEquals(0.0, troncon.getPoids(Critere.NB_REMONTEES), 1e-9);
        assertEquals(1.0, teleski.getPoids(Critere.NB_REMONTEES), 1e-9);
    }

    // ---------------- Contraintes de l'usager ----------------

    @Test
    @DisplayName("Une piste rouge est refusée à un usager de niveau bleu")
    void niveauMax() {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        assertTrue(troncon.estAutorisee(criteres));
        criteres.setNiveauMax(Niveau.BLEUE);
        assertFalse(troncon.estAutorisee(criteres));
    }

    @Test
    @DisplayName("Un type de remontée exclu est refusé")
    void typeExclu() {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.exclureType(TypeRemontee.TELESKI);
        assertFalse(teleski.estAutorisee(criteres));
    }

    @Test
    @DisplayName("Une installation évitée ou fermée n'est pas autorisée")
    void eviteeOuFermee() {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.eviter("P1");
        assertFalse(troncon.estAutorisee(criteres)); // éviter la piste évite son tronçon

        CriteresRecherche sansContrainte = new CriteresRecherche(Critere.DUREE);
        teleski.fermer();
        assertFalse(teleski.estAutorisee(sansContrainte));
    }
}
