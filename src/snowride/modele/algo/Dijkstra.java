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

/**
 * Recherche du meilleur itinéraire entre deux points avec l'algorithme de Dijkstra.
 * On ne passe que par les liaisons autorisées par les critères de l'usager.
 * Tous les poids sont positifs (durée, longueur, nombre de remontées),
 * donc Dijkstra donne bien le chemin optimal.
 * La file de priorité donne une complexité en O((n + m) log n),
 * avec n points et m liaisons.
 * En cas d'égalité sur le critère, on garde le chemin le plus rapide.
 */
public final class Dijkstra {
    // marge pour comparer deux nombres à virgule sans erreur d'arrondi
    private static final double EPSILON = 1e-9;

    /**
     * Ce qu'on met dans la file de priorité : un point avec le coût pour y arriver
     * et la durée. La file sort d'abord le plus petit coût, puis la plus petite durée.
     */
    private record Etiquette(Point point, double cout, double duree) implements Comparable<Etiquette> {
        @Override
        public int compareTo(Etiquette autre) {
            if (Math.abs(cout - autre.cout) > EPSILON) {
                return Double.compare(cout, autre.cout);
            }
            return Double.compare(duree, autre.duree);
        }
    }

    // classe utilitaire : que des méthodes static, on ne crée pas d'objet
    private Dijkstra() {

    }

    /**
     * Cherche le meilleur itinéraire selon le critère choisi
     * (le plus rapide, le plus court ou le moins de remontées).
     * Lance AucunItineraireException si aucun chemin ne respecte les critères.
     */
    public static Itineraire rechercher(DomaineSkiable domaine, Point depart, Point arrivee,
                                        CriteresRecherche criteres) throws AucunItineraireException {
        return rechercher(domaine, depart, arrivee, criteres, liaison -> liaison.getPoids(criteres.getCritere()));
    }

    /**
     * Recherche multicritère : minimise une somme pondérée de durée, de distance et de remontées.
     * Le poids d'un arc vaut temps × minutes + distance × kilomètres + remontees × (1 si remontée).
     * Les poids doivent être positifs ou nuls, avec au moins un non nul.
     */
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

    /**
     * Le vrai Dijkstra, commun aux deux recherches.
     * La seule différence entre elles, c'est la fonction "poids" qui donne
     * le coût de chaque arc.
     */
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

            // un point peut être plusieurs fois dans la file : on ne traite que la première sortie
            if (definitifs.contains(u)) {
                continue;
            }
            definitifs.add(u);
            if (u.equals(arrivee)) {
                break;
            }

            // relâchement des arcs sortants de u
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

    /** Vrai si le nouveau chemin est meilleur : coût plus petit, ou même coût mais plus rapide. */
    private static boolean estMeilleur(double cout, double duree, double coutActuel, double dureeActuelle) {
        if (cout < coutActuel - EPSILON) {
            return true;
        }
        return Math.abs(cout - coutActuel) <= EPSILON && duree < dureeActuelle - EPSILON;
    }

    /**
     * Refait le chemin en partant de l'arrivée et en remontant arc par arc
     * jusqu'au départ, puis on retourne la liste pour l'avoir dans le bon ordre.
     */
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