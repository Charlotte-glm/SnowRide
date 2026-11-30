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

public final class Accessibilite {
    private Accessibilite() {

    }


    public static Set<Point> pointsAccessibles(DomaineSkiable domaine, Point depart) {
        return parcoursLargeur(domaine, depart, Collections.emptySet());
    }


    public static Set<Point> pointsPerdus(DomaineSkiable domaine, Point reference, Set<Liaison> fermees) {
        Set<Point> avant = parcoursLargeur(domaine, reference, Collections.emptySet());
        Set<Point> apres = parcoursLargeur(domaine, reference, fermees);
        Set<Point> perdus = new LinkedHashSet<>(avant);
        perdus.removeAll(apres);
        return perdus;
    }


    public static Set<Point> pointsPerdus(DomaineSkiable domaine, Point reference, Installation installation) {
        return pointsPerdus(domaine, reference, liaisonsDe(installation));
    }


    public static Set<Liaison> liaisonsDe(Installation installation) {
        Set<Liaison> liaisons = new HashSet<>();
        if (installation instanceof Piste p) {
            liaisons.addAll(p.getTroncons());
        } else if (installation instanceof Liaison l) {
            liaisons.add(l);
        }
        return liaisons;
    }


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
                if (!decouverts.contains(v)) {
                    decouverts.add(v);
                    file.add(v);
                }
            }
        }
        return decouverts;
    }
}
