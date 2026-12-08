package snowride.modele.algo;

import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Calcule le nombre maximum de skieurs par heure qui peuvent aller d'un point
 * (la source) à un autre (le puits), avec l'algorithme d'Edmonds-Karp.
 * Seules les remontées ont une capacité (skieurs/h). Les pistes sont
 * considérées comme illimitées. Si on peut aller de la source au puits
 * uniquement par des pistes, le flot est donc illimité.
 * Le calcul se fait dès la création de l'objet. On trouve aussi la coupe
 * minimale, c'est-à-dire les remontées qui forment le goulot d'étranglement.
 */

public class FlotMaximal {
    /** Valeur utilisée pour une capacité illimitée (les pistes). */
    public static final long INFINI = Long.MAX_VALUE;

    private final DomaineSkiable domaine;
    private final Point source;
    private final Point puits;

    // flux actuel sur chaque liaison (0 si absente)
    private final Map<Liaison, Long> flux = new HashMap<>();

    // pour chaque point, les liaisons qui arrivent sur lui (utile pour reculer sur un arc)
    private final Map<Point, List<Liaison>> predecesseurs = new HashMap<>();

    private long valeur;
    private boolean illimite;
    private final List<Remontee> coupeMinimale = new ArrayList<>();

    /**
     * Lance tout le calcul : flot maximal puis coupe minimale
     * (pas de coupe si le flot est illimité).
     * La source et le puits doivent être différents.
     */
    public FlotMaximal(DomaineSkiable domaine, Point source, Point puits) {
        if (source.equals(puits)) {
            throw new IllegalArgumentException("La source et le puits doivent être différents");
        }
        this.domaine = domaine;
        this.source = source;
        this.puits = puits;
        construirePredecesseurs();
        calculer();
        if (!illimite) {
            calculerCoupeMinimale();
        }
    }

    // ---------------- Algorithme ----------------

    /** Remplit la map des prédécesseurs (le domaine ne garde que les successeurs). */
    private void construirePredecesseurs() {
        for (Point p : domaine.getPoints()) {
            predecesseurs.put(p, new ArrayList<>());
        }
        for (Liaison l : domaine.getLiaisons()) {
            predecesseurs.get(l.getArrivee()).add(l);
        }
    }

    /**
     * Boucle principale d'Edmonds-Karp : tant qu'on trouve un chemin
     * augmentant, on augmente le flux le long de ce chemin du plus petit
     * résiduel rencontré. Quand il n'y en a plus, le flot est maximal.
     */
    private void calculer() {
        valeur = 0;
        illimite = false;

        while (true) {
            Map<Point, Liaison> arcUtilise = new HashMap<>();
            Map<Point, Boolean> enAvant = new HashMap<>();

            if (!chercherCheminAugmentant(arcUtilise, enAvant)) {
                return;
            }

            // 1) Capacité résiduelle minimale le long du chemin
            long increment = INFINI;
            Point courant = puits;
            while (!courant.equals(source)) {
                Liaison l = arcUtilise.get(courant);
                long residuel = enAvant.get(courant) ? residuelAvant(l) : getFlux(l);
                increment = Math.min(increment, residuel);
                courant = enAvant.get(courant) ? l.getDepart() : l.getArrivee();
            }

            // chemin fait seulement de pistes : rien ne limite le passage
            if (increment == INFINI) {
                illimite = true;
                return;
            }

            // 2) Mise à jour du flux le long du chemin
            courant = puits;
            while (!courant.equals(source)) {
                Liaison l = arcUtilise.get(courant);
                if (enAvant.get(courant)) {
                    flux.put(l, getFlux(l) + increment);   // arc pris dans son sens
                    courant = l.getDepart();
                } else {
                    flux.put(l, getFlux(l) - increment);   // arc pris à l'envers : on annule du flux
                    courant = l.getArrivee();
                }
            }
            valeur += increment;
        }
    }

    /**
     * Cherche un chemin augmentant de la source au puits avec un parcours en largeur.
     * On peut avancer sur un arc s'il reste de la place, ou reculer sur un arc
     * qui a déjà du flux (pour le redistribuer ailleurs).
     * Les deux maps sont remplies pour pouvoir remonter le chemin ensuite.
     * Renvoie vrai si le puits a été atteint.
     */
    private boolean chercherCheminAugmentant(Map<Point, Liaison> arcUtilise, Map<Point, Boolean> enAvant) {
        Set<Point> visites = new HashSet<>();
        Queue<Point> file = new ArrayDeque<>();
        visites.add(source);
        file.add(source);

        while (!file.isEmpty()) {
            Point u = file.poll();

            // arcs sortants, pris dans leur sens
            for (Liaison l : domaine.getSuccesseurs(u)) {
                Point v = l.getArrivee();
                if (l.estOuverte() && !visites.contains(v) && residuelAvant(l) > 0) {
                    visites.add(v);
                    arcUtilise.put(v, l);
                    enAvant.put(v, true);
                    if (v.equals(puits)) return true;
                    file.add(v);
                }
            }

            // arcs entrants, pris à l'envers
            for (Liaison l : predecesseurs.get(u)) {
                Point v = l.getDepart();
                if (l.estOuverte() && !visites.contains(v) && getFlux(l) > 0) {
                    visites.add(v);
                    arcUtilise.put(v, l);
                    enAvant.put(v, false);
                    if (v.equals(puits)) return true;
                    file.add(v);
                }
            }
        }
        return false;
    }

    /**
     * Trouve la coupe minimale une fois le flot maximal atteint.
     * On regarde les points encore atteignables depuis la source ; les remontées
     * qui partent de ces points vers un point non atteignable sont saturées :
     * ce sont elles qui bloquent.
     */
    private void calculerCoupeMinimale() {
        Map<Point, Liaison> arcUtilise = new HashMap<>();
        Map<Point, Boolean> enAvant = new HashMap<>();
        chercherCheminAugmentant(arcUtilise, enAvant);

        Set<Point> atteignables = new HashSet<>(arcUtilise.keySet());
        atteignables.add(source);

        for (Liaison l : domaine.getLiaisons()) {
            if (l.estOuverte()
                    && atteignables.contains(l.getDepart())
                    && !atteignables.contains(l.getArrivee())
                    && l instanceof Remontee) {
                coupeMinimale.add((Remontee) l);
            }
        }
    }

    // ---------------- Capacités ----------------

    /** Capacité d'un arc : 0 si fermé, la capacité pour une remontée, illimitée pour une piste. */
    private long capacite(Liaison l) {
        if (!l.estOuverte()) {
            return 0;
        }
        if (l instanceof Remontee) {
            return ((Remontee) l).getCapacite();
        }
        return INFINI;
    }

    /** Place qui reste sur un arc (capacité moins le flux déjà passé). */
    private long residuelAvant(Liaison l) {
        long c = capacite(l);
        return (c == INFINI) ? INFINI : c - getFlux(l);
    }

    // ---------------- Résultats ----------------

    /** Valeur du flot maximal en skieurs par heure (sans sens si le flot est illimité). */
    public long getValeur() {
        return valeur;
    }

    /** Vrai si on peut aller de la source au puits par des pistes seulement. */
    public boolean estIllimite() {
        return illimite;
    }

    /** Flux qui passe sur une liaison dans la solution trouvée. */
    public long getFlux(Liaison l) {
        return flux.getOrDefault(l, 0L);
    }

    /** Part de la capacité utilisée sur une remontée (1.0 = saturée). */
    public double getTauxSaturation(Remontee r) {
        return (double) getFlux(r) / r.getCapacite();
    }

    /** Les remontées qui limitent le débit (le goulot d'étranglement). */
    public List<Remontee> getCoupeMinimale() {
        return new ArrayList<>(coupeMinimale);
    }

    public Point getSource() {
        return source;
    }

    public Point getPuits() {
        return puits;
    }
}