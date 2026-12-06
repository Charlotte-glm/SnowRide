
package snowride.modele.algo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParcoursGlisseTest {

    private DomaineSkiable domaine;
    private Point sommet;

    @BeforeEach
    void setUp() throws DonneesInvalidesException, ElementIntrouvableException {
        domaine = DomaineExemple.creer();
        sommet = domaine.getPoint("S");
    }

    private static List<String> ids(Itineraire it) {
        return it.getEtapes().stream()
                .map(liaison -> liaison.getId())
                .toList();
    }

    @Test
    @DisplayName("Trouver le parcours le plus rapide avec une descente")
    void uneDescente() throws AucunItineraireException {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);

        Itineraire it = ParcoursGlisse.rechercher(domaine, sommet, criteres);

        assertEquals(List.of("P4-1"), ids(it));
        assertEquals(4.0, it.getDureeTotale(), 1e-9);
    }

    @Test
    @DisplayName("Plusieurs tronçons successifs comptent comme une seule descente")
    void plusieursTronconsUneDescente() throws AucunItineraireException {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.setLongueurMinDescente(5000);

        Itineraire it = ParcoursGlisse.rechercher(domaine, sommet, criteres);

        assertEquals(List.of("P6-1", "P7-1", "P3-1"), ids(it));
        assertEquals(13.0, it.getDureeTotale(), 1e-9);
    }

    @Test
    @DisplayName("Respecter exactement deux descentes")
    void deuxDescentes() throws AucunItineraireException {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.setNbDescentes(2);

        Itineraire it = ParcoursGlisse.rechercher(domaine, sommet, criteres);

        assertEquals(List.of("P4-1", "R2", "P4-1"), ids(it));
        assertEquals(15.0, it.getDureeTotale(), 1e-9);
    }

    @Test
    @DisplayName("Respecter la durée maximale")
    void dureeMaximale() {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.setDureeMax(3);

        assertThrows(AucunItineraireException.class,
                () -> ParcoursGlisse.rechercher(domaine, sommet, criteres));
    }

    @Test
    @DisplayName("Refuser une descente dont la longueur minimale est impossible")
    void longueurMinimaleImpossible() {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.setLongueurMinDescente(7000);

        assertThrows(AucunItineraireException.class,
                () -> ParcoursGlisse.rechercher(domaine, sommet, criteres));
    }

    @Test
    @DisplayName("Revenir au point de départ après une descente")
    void retourAuDepart() throws AucunItineraireException {
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.setRetourAuDepart(true);

        Itineraire it = ParcoursGlisse.rechercher(domaine, sommet, criteres);

        assertEquals(List.of("P4-1", "R2"), ids(it));
        assertEquals(11.0, it.getDureeTotale(), 1e-9);
    }

    @Test
    @DisplayName("Refuser le retour au départ lorsque toutes les remontées sont fermées")
    void retourAuDepartImpossibleSansRemontee() {
        domaine.getRemontees().forEach(Remontee::fermer);

        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        criteres.setRetourAuDepart(true);

        assertThrows(AucunItineraireException.class,
                () -> ParcoursGlisse.rechercher(domaine, sommet, criteres));
    }


    @Test
    @DisplayName("Refuser trois descentes lorsque la durée maximale est insuffisante")
    void troisDescentesEnVingtMinutesImpossible() throws AucunItineraireException {
        CriteresRecherche criteres26 = new CriteresRecherche(Critere.DUREE);
        criteres26.setNbDescentes(3);
        criteres26.setDureeMax(26);

        Itineraire parcours = ParcoursGlisse.rechercher(domaine, sommet, criteres26);

        assertEquals(List.of("P4-1", "R2", "P4-1", "R2", "P4-1"), ids(parcours));
        assertEquals(26.0, parcours.getDureeTotale(), 1e-9);

        CriteresRecherche criteres20 = new CriteresRecherche(Critere.DUREE);
        criteres20.setNbDescentes(3);
        criteres20.setDureeMax(20);

        assertThrows(AucunItineraireException.class,
                () -> ParcoursGlisse.rechercher(domaine, sommet, criteres20));
    }

}

