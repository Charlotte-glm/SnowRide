package snowride.controleur;

import java.util.Collection;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.*;
import snowride.modele.algo.*;

/** Opérations disponibles depuis le menu de la station. */
public class ControleurStation {
    private final DomaineSkiable domaine;

    public ControleurStation(DomaineSkiable domaine) {
        this.domaine = domaine;
    }

    public String nomDuDomaine() {
        return domaine.getNom();
    }

    public Collection<Point> points() {
        return domaine.getPoints();
    }

    public Collection<Installation> installationsOuvertes() {
        return domaine.getInstallationsParEtat(true);
    }

    /** Recherche le trajet le plus rapide entre deux identifiants de point. */
    public Itineraire trajetRapide(String depart, String arrivee)
            throws ElementIntrouvableException, AucunItineraireException {
        return Dijkstra.rechercher(domaine, domaine.getPoint(depart), domaine.getPoint(arrivee),
                new CriteresRecherche(Critere.DUREE));
    }
}
