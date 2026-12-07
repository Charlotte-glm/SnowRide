package snowride.modele.algo;

import snowride.exceptions.AucunItineraireException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Point;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public final class Dijkstra {
    private static final double EPSILON = 1e-9;


    private record Etiquette(Point point, double cout, double duree) implements Comparable<Etiquette> {
        @Override
        public int compareTo(Etiquette autre) {
            if (Math.abs(cout - autre.cout) > EPSILON) {
                return Double.compare(cout, autre.cout);
            }
            return Double.compare(duree, autre.duree);
        }
    }

    private Dijkstra() {

    }


    public static Itineraire rechercher(DomaineSkiable domaine, Point depart, Point arrivee,
                                        CriteresRecherche criteres) throws AucunItineraireException {
        return rechercher(domaine, depart, arrivee, criteres, liaison -> liaison.getPoids(criteres.getCritere()));
    }

    /** Minimise une somme pondérée de durée, de distance et de remontées. */
    public static Itineraire rechercherPondere(DomaineSkiable domaine, Point depart, Point arrivee,
                                               CriteresRecherche criteres, int temps, int distance, int remontees)
            throws AucunItineraireException {
        if (temps < 0 || distance < 0 || remontees < 0 || temps == 0 && distance == 0 && remontees == 0) {
            throw new IllegalArgumentException("Choisis des poids positifs ou nuls, dont au moins un non nul.");
        }
        return rechercher(domaine, depart, arrivee, criteres,
                l -> temps * l.getDuree() + distance * (l.getLongueur() / 1000.0)
                        + remontees * l.getPoids(Critere.NB_REMONTEES));
    }

    private static Itineraire rechercher(DomaineSkiable domaine, Point depart, Point arrivee,
                                         CriteresRecherche criteres, java.util.function.ToDoubleFunction<Liaison> poids)
            throws AucunItineraireException {
        if (depart.equals(arrivee)) {
            return new Itineraire(depart, arrivee, List.of());
        }

        Map<Point, Double> cout = new HashMap<>();
        Map<Point, Double> duree = new HashMap<>();
        Map<Point, Liaison> arcPrecedent = new HashMap<>();
        Set<Point> definitifs = new HashSet<>();
        PriorityQueue<Etiquette> file = new PriorityQueue<>();

        cout.put(depart, 0.0);
        duree.put(depart, 0.0);
        file.add(new Etiquette(depart, 0, 0));

        while (!file.isEmpty()) {
            Etiquette e = file.poll();
            Point u = e.point();

            if (definitifs.contains(u)) {
                continue;
            }
            definitifs.add(u);
            if (u.equals(arrivee)) {
                break;
            }


            for (Liaison l : domaine.getSuccesseurs(u)) {
                if (!l.estAutorisee(criteres)) {
                    continue;
                }
                Point v = l.getArrivee();
                if (definitifs.contains(v)) {
                    continue;
                }
                double nouveauCout = e.cout() + poids.applyAsDouble(l);
                double nouvelleDuree = e.duree() + l.getDuree();

                if (!cout.containsKey(v) || estMeilleur(nouveauCout, nouvelleDuree, cout.get(v), duree.get(v))) {
                    cout.put(v, nouveauCout);
                    duree.put(v, nouvelleDuree);
                    arcPrecedent.put(v, l);
                    file.add(new Etiquette(v, nouveauCout, nouvelleDuree));
                }
            }
        }

        if (!arcPrecedent.containsKey(arrivee)) {
            throw new AucunItineraireException("Aucun itinéraire de " + depart.getNom() + " à "
                    + arrivee.getNom() + " ne respecte ces contraintes.");
        }
        return new Itineraire(depart, arrivee, reconstruireChemin(depart, arrivee, arcPrecedent));
    }


    private static boolean estMeilleur(double cout, double duree, double coutActuel, double dureeActuelle) {
        if (cout < coutActuel - EPSILON) {
            return true;
        }
        return Math.abs(cout - coutActuel) <= EPSILON && duree < dureeActuelle - EPSILON;
    }


    private static List<Liaison> reconstruireChemin(Point depart, Point arrivee, Map<Point, Liaison> arcPrecedent) {
        List<Liaison> chemin = new ArrayList<>();
        Point courant = arrivee;
        while (!courant.equals(depart)) {
            Liaison l = arcPrecedent.get(courant);
            chemin.add(l);
            courant = l.getDepart();
        }
        Collections.reverse(chemin);
        return chemin;
    }
}
