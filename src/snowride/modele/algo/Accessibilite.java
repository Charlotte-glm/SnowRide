package snowride.modele.algo;

import snowride.modele.DomaineSkiable;
import snowride.modele.Installation;
import snowride.modele.Liaison;
import snowride.modele.Piste;
import snowride.modele.Point;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Calcule quels points on peut atteindre depuis un point de départ,
 * avec un parcours en largeur (BFS) sur les liaisons ouvertes.
 * Sert aussi au gestionnaire : savoir quels points deviennent
 * inaccessibles si on ferme une piste ou une remontée.
 */
public final class Accessibilite {
    // classe utilitaire : que des méthodes static, on ne crée pas d'objet
    private Accessibilite() {

    }

    /** Tous les points qu'on peut atteindre depuis le départ (le départ compris). */
    public static Set<Point> pointsAccessibles(DomaineSkiable domaine, Point depart) {
        return parcoursLargeur(domaine, depart, Collections.emptySet());
    }

    /**
     * Les points qu'on pouvait atteindre depuis la référence et qu'on ne peut
     * plus atteindre si les liaisons données sont fermées.
     * On fait un parcours avant, un parcours après, et on garde la différence.
     */
    public static Set<Point> pointsPerdus(DomaineSkiable domaine, Point reference, Set<Liaison> fermees) {
        Set<Point> avant = parcoursLargeur(domaine, reference, Collections.emptySet());
        Set<Point> apres = parcoursLargeur(domaine, reference, fermees);
        Set<Point> perdus = new LinkedHashSet<>(avant);
        perdus.removeAll(apres);
        return perdus;
    }

    /** Même chose, mais pour la fermeture d'une seule piste ou remontée. */
    public static Set<Point> pointsPerdus(DomaineSkiable domaine, Point reference, Installation installation) {
        return pointsPerdus(domaine, reference, liaisonsDe(installation));
    }

    /**
     * Les arcs qui correspondent à une installation :
     * tous les tronçons pour une piste, la remontée elle-même pour une remontée.
     */
    public static Set<Liaison> liaisonsDe(Installation installation) {
        Set<Liaison> liaisons = new HashSet<>();
        if (installation instanceof Piste p) {
            liaisons.addAll(p.getTroncons());
        } else if (installation instanceof Liaison l) {
            liaisons.add(l);
        }
        return liaisons;
    }

    /**
     * Parcours en largeur classique avec une file.
     * On ne passe pas par les liaisons fermées ni par celles à ignorer
     * (ça permet de simuler une fermeture sans vraiment fermer).
     */
    private static Set<Point> parcoursLargeur(DomaineSkiable domaine, Point depart, Set<Liaison> ignorees) {
        Set<Point> decouverts = new LinkedHashSet<>();
        Queue<Point> file = new ArrayDeque<>();
        decouverts.add(depart);
        file.add(depart);

        while (!file.isEmpty()) {
            Point u = file.poll();
            for (Liaison l : domaine.getSuccesseurs(u)) {
                if (!l.estOuverte() || ignorees.contains(l)) {
                    continue;
                }
                Point v = l.getArrivee();
                // on ajoute v à la file seulement s'il n'a pas déjà été vu
                if (!decouverts.contains(v)) {
                    decouverts.add(v);
                    file.add(v);
                }
            }
        }
        return decouverts;
    }
}