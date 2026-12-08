package snowride.modele.algo;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import snowride.exceptions.AucunItineraireException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.TronconPiste;

/** Recherche le parcours de glisse de durée minimale par un Dijkstra sur des états de descente. */
public final class ParcoursGlisse {
    // classe utilitaire : que des méthodes static, on ne crée pas d'objet
    private ParcoursGlisse() {
    }

    /**
     * Trouve un parcours qui réalise le nombre exact de descentes demandé.
     * Une succession de tronçons sans remontée intermédiaire forme une seule descente.
     */
    public static Itineraire rechercher(DomaineSkiable domaine, Point depart, CriteresRecherche criteres)
            throws AucunItineraireException {
        int cibleDescentes = criteres.getNbDescentes();
        int longueurMin = criteres.getLongueurMinDescente();
        Map<Etat, Etiquette> meilleures = new HashMap<>();
        PriorityQueue<Etiquette> file = new PriorityQueue<>(
                Comparator.comparingDouble(Etiquette::duree).thenComparingLong(Etiquette::ordre));
        Etat debut = new Etat(depart, 0, false, 0);
        Etiquette initiale = new Etiquette(debut, 0, 0, null, null);
        meilleures.put(debut, initiale);
        file.add(initiale);
        long ordre = 1;

        while (!file.isEmpty()) {
            Etiquette courante = file.remove();
            Etat etat = courante.etat();
            if (meilleures.get(etat) != courante) {
                continue;
            }
            boolean descenteValide = !etat.enDescente() || etat.longueurDescente() >= longueurMin;
            if (etat.descentes() == cibleDescentes && descenteValide
                    && (!criteres.isRetourAuDepart() || etat.point().equals(depart))) {
                return reconstruire(depart, courante);
            }

            for (Liaison liaison : domaine.getSuccesseurs(etat.point())) {
                if (!liaison.estAutorisee(criteres)) {
                    continue;
                }

                boolean descend = liaison instanceof TronconPiste;
                int nbDescentes = etat.descentes();
                if (descend && !etat.enDescente()) {
                    if (nbDescentes == cibleDescentes) {
                        continue;
                    }
                    nbDescentes++;
                }
                if (!descend && !descenteValide) {
                    continue;
                }

                double duree = courante.duree() + liaison.getDuree();
                if (duree > criteres.getDureeMax()) {
                    continue;
                }

                // Au-delà du minimum, les longueurs ont le même effet sur la suite du parcours.
                int longueur = descend
                        ? (int) Math.min(longueurMin, (long) etat.longueurDescente() + liaison.getLongueur())
                        : 0;
                Etat suivant = new Etat(liaison.getArrivee(), nbDescentes, descend, longueur);
                Etiquette precedente = meilleures.get(suivant);
                if (precedente == null || duree < precedente.duree()) {
                    Etiquette nouvelle = new Etiquette(suivant, duree, ordre++, courante, liaison);
                    meilleures.put(suivant, nouvelle);
                    file.add(nouvelle);
                }
            }
        }
        throw new AucunItineraireException("Aucun parcours de glisse ne respecte ces contraintes.");
    }

    /** Refait le chemin en remontant les étiquettes de parent en parent depuis la fin. */
    private static Itineraire reconstruire(Point depart, Etiquette fin) {
        ArrayDeque<Liaison> liaisons = new ArrayDeque<>();
        for (Etiquette e = fin; e.arc() != null; e = e.parent()) {
            liaisons.addFirst(e.arc());
        }
        return new Itineraire(depart, fin.etat().point(), List.copyOf(liaisons));
    }

    /**
     * Un état de la recherche : on est à tel point, on a fait tant de descentes,
     * on est en train de descendre ou non, et la longueur de la descente en cours.
     * Le même point peut donc être visité dans plusieurs états différents.
     */
    private record Etat(Point point, int descentes, boolean enDescente, int longueurDescente) {
    }

    /** Un état avec la durée pour y arriver et l'arc d'où on vient (pour refaire le chemin). */
    private record Etiquette(Etat etat, double duree, long ordre, Etiquette parent, Liaison arc) {
    }
}