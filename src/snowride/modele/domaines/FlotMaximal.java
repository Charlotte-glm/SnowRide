package snowride.modele.domaines;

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


public class FlotMaximal {
    public static final long INFINI = Long.MAX_VALUE;

    private final DomaineSkiable domaine;
    private final Point source;
    private final Point puits;

    private final Map<Liaison, Long> flux = new HashMap<>();

    private final Map<Point, List<Liaison>> predecesseurs = new HashMap<>();

    private long valeur;
    private boolean illimite;
    private final List<Remontee> coupeMinimale = new ArrayList<>();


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

    private void construirePredecesseurs() {
        for (Point p : domaine.getPoints()) {
            predecesseurs.put(p, new ArrayList<>());
        }
        for (Liaison l : domaine.getLiaisons()) {
            predecesseurs.get(l.getArrivee()).add(l);
        }
    }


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


    private boolean chercherCheminAugmentant(Map<Point, Liaison> arcUtilise, Map<Point, Boolean> enAvant) {
        Set<Point> visites = new HashSet<>();
        Queue<Point> file = new ArrayDeque<>();
        visites.add(source);
        file.add(source);

        while (!file.isEmpty()) {
            Point u = file.poll();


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

    private long capacite(Liaison l) {
        if (!l.estOuverte()) {
            return 0;
        }
        if (l instanceof Remontee) {
            return ((Remontee) l).getCapacite();
        }
        return INFINI;
    }


    private long residuelAvant(Liaison l) {
        long c = capacite(l);
        return (c == INFINI) ? INFINI : c - getFlux(l);
    }

    // ---------------- Résultats ----------------

    public long getValeur() {
        return valeur;
    }


    public boolean estIllimite() {
        return illimite;
    }


    public long getFlux(Liaison l) {
        return flux.getOrDefault(l, 0L);
    }


    public double getTauxSaturation(Remontee r) {
        return (double) getFlux(r) / r.getCapacite();
    }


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

