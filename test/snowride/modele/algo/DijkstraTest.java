package snowride.modele.algo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Niveau;
import snowride.modele.Point;
import snowride.modele.TypeRemontee;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DijkstraTest {
    private DomaineSkiable domaine;
    private Point village;
    private Point plateau;
    private Point col;
    private Point sommet;

    @BeforeEach
    void setUp() throws DonneesInvalidesException, ElementIntrouvableException {
        domaine = DomaineExemple.creer();
        village = domaine.getPoint("V");
        plateau = domaine.getPoint("P");
        col = domaine.getPoint("L");
        sommet = domaine.getPoint("S");
    }

    /** @return les identifiants des arcs de l'itinéraire, dans l'ordre */
    private static List<String> ids(Itineraire it) {
        List<String> ids = new ArrayList<>();
        for (Liaison l : it.getEtapes()) {
            ids.add(l.getId());
        }
        return ids;
    }

    @Test
    @DisplayName("Sommet -> Village au plus rapide : P4 puis P1, 9 min (exemple du rendu 2)")
    void plusRapide() throws AucunItineraireException {
        Itineraire it = Dijkstra.rechercher(domaine, sommet, village, new CriteresRecherche(Critere.DUREE));
        assertEquals(List.of("P4-1", "P1-1"), ids(it));
        assertEquals(9.0, it.getDureeTotale(), 1e-9);
    }

    @Test
    @DisplayName("Sommet -> Village avec pistes bleues max : P6, P7, P3, 13 min (exemple du rendu 2)")
    void niveauBleu() throws AucunItineraireException {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.setNiveauMax(Niveau.BLEUE);
        Itineraire it = Dijkstra.rechercher(domaine, sommet, village, criteres);
        assertEquals(List.of("P6-1", "P7-1", "P3-1"), ids(it));
        assertEquals(13.0, it.getDureeTotale(), 1e-9);
    }

    @Test
    @DisplayName("Sommet -> Village au plus court : P4 puis P1, 4100 m")
    void plusCourt() throws AucunItineraireException {
        Itineraire it = Dijkstra.rechercher(domaine, sommet, village, new CriteresRecherche(Critere.LONGUEUR));
        assertEquals(4100, it.getLongueurTotale());
    }

    @Test
    @DisplayName("Village -> Sommet avec le moins de remontées : 2 remontées (R1 puis R2)")
    void moinsDeRemontees() throws AucunItineraireException {
        Itineraire it = Dijkstra.rechercher(domaine, village, sommet, new CriteresRecherche(Critere.NB_REMONTEES));
        assertEquals(2, it.getNbRemontees());
        assertEquals(List.of("R1", "R2"), ids(it));
    }

    @Test
    @DisplayName("Éviter P4 donne P5 puis P1 (11 min)")
    void eviterPiste() throws AucunItineraireException {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.eviter("P4");
        Itineraire it = Dijkstra.rechercher(domaine, sommet, village, criteres);
        assertEquals(List.of("P5-1", "P1-1"), ids(it));
        assertEquals(11.0, it.getDureeTotale(), 1e-9);
    }

    @Test
    @DisplayName("Après fermeture de P4, l'itinéraire le plus rapide change (P5 puis P1)")
    void apresFermeture() throws AucunItineraireException, ElementIntrouvableException {
        domaine.getInstallation("P4").fermer();
        Itineraire it = Dijkstra.rechercher(domaine, sommet, village, new CriteresRecherche(Critere.DUREE));
        assertEquals(List.of("P5-1", "P1-1"), ids(it));
    }

    @Test
    @DisplayName("Col -> Sommet sans télésiège : aucun itinéraire")
    void aucunItineraire() {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.exclureType(TypeRemontee.TELESIEGE);
        assertThrows(AucunItineraireException.class,
                () -> Dijkstra.rechercher(domaine, col, sommet, criteres));
    }

    @Test
    @DisplayName("Village -> Plateau quand R1 est fermée : aucun itinéraire (zone coupée)")
    void zoneCoupee() throws ElementIntrouvableException {
        domaine.getInstallation("R1").fermer();
        assertThrows(AucunItineraireException.class,
                () -> Dijkstra.rechercher(domaine, village, plateau, new CriteresRecherche(Critere.DUREE)));
    }

    @Test
    @DisplayName("Départ = arrivée : itinéraire vide de 0 min (cas limite)")
    void departEgalArrivee() throws AucunItineraireException {
        Itineraire it = Dijkstra.rechercher(domaine, village, village, new CriteresRecherche(Critere.DUREE));
        assertTrue(it.estVide());
        assertEquals(0.0, it.getDureeTotale(), 1e-9);
    }
}
