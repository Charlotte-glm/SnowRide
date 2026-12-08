package snowride.modele.algo;

import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Le résultat d'une recherche : un chemin dans le graphe, donc la suite des
 * liaisons à prendre dans l'ordre, du départ jusqu'à l'arrivée.
 * Il sait calculer ses totaux (durée, longueur, remontées, dénivelé).
 */
public class Itineraire {
    private final Point depart;
    private final Point arrivee;
    private final List<Liaison> etapes;

    /** Crée l'itinéraire. On copie la liste pour qu'elle ne soit pas modifiée de l'extérieur. */
    public Itineraire(Point depart, Point arrivee, List<Liaison> etapes) {
        this.depart = depart;
        this.arrivee = arrivee;
        this.etapes = new ArrayList<>(etapes);
    }

    public Point getDepart() {
        return depart;
    }

    public Point getArrivee() {
        return arrivee;
    }

    /** Les liaisons à prendre, dans l'ordre (lecture seule). */
    public List<Liaison> getEtapes() {
        return Collections.unmodifiableList(etapes);
    }

    /** Vrai s'il n'y a aucune étape. */
    public boolean estVide() {
        return etapes.isEmpty();
    }

    /** Durée totale en minutes. */
    public double getDureeTotale() {
        double total = 0;
        for (Liaison l : etapes) {
            total += l.getDuree();
        }
        return total;
    }

    /** Longueur totale en mètres. */
    public int getLongueurTotale() {
        int total = 0;
        for (Liaison l : etapes) {
            total += l.getLongueur();
        }
        return total;
    }

    /** Nombre de remontées prises sur le trajet. */
    public int getNbRemontees() {
        int nb = 0;
        for (Liaison l : etapes) {
            if (l instanceof Remontee) {
                nb++;
            }
        }
        return nb;
    }

    /** Dénivelé total descendu à ski (en mètres), donc seulement sur les pistes. */
    public int getDeniveleDescendu() {
        int total = 0;
        for (Liaison l : etapes) {
            if (!(l instanceof Remontee)) {
                total += l.getDenivele();
            }
        }
        return total;
    }

    /** Dénivelé total monté (en mètres), donc seulement avec les remontées. */
    public int getDeniveleMonte() {
        int total = 0;
        for (Liaison l : etapes) {
            if (l instanceof Remontee) {
                total += l.getDenivele();
            }
        }
        return total;
    }

    // affichage étape par étape puis les totaux, utilisé par la console
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Itinéraire ").append(depart.getNom()).append(" -> ").append(arrivee.getNom()).append(" :\n");
        int numero = 1;
        for (Liaison l : etapes) {
            sb.append(String.format("  %d. %s %s [%s] : %s -> %s (%.0f min)%n",
                    numero++, l.getId(), l.getNom(), l.getDescriptionType(),
                    l.getDepart().getNom(), l.getArrivee().getNom(), l.getDuree()));
        }
        sb.append(String.format("  Total : %.0f min, %d m, %d remontée(s), %d m descendus, %d m montés",
                getDureeTotale(), getLongueurTotale(), getNbRemontees(),
                getDeniveleDescendu(), getDeniveleMonte()));
        return sb.toString();
    }
}