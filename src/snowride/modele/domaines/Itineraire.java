package snowride.modele.domaines;

import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Itineraire {
    private final Point depart;
    private final Point arrivee;
    private final List<Liaison> etapes;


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

    public List<Liaison> getEtapes() {
        return Collections.unmodifiableList(etapes);
    }

    public boolean estVide() {
        return etapes.isEmpty();
    }


    public double getDureeTotale() {
        double total = 0;
        for (Liaison l : etapes) {
            total += l.getDuree();
        }
        return total;
    }


    public int getLongueurTotale() {
        int total = 0;
        for (Liaison l : etapes) {
            total += l.getLongueur();
        }
        return total;
    }

    public int getNbRemontees() {
        int nb = 0;
        for (Liaison l : etapes) {
            if (l instanceof Remontee) {
                nb++;
            }
        }
        return nb;
    }


    public int getDeniveleDescendu() {
        int total = 0;
        for (Liaison l : etapes) {
            if (!(l instanceof Remontee)) {
                total += l.getDenivele();
            }
        }
        return total;
    }


    public int getDeniveleMonte() {
        int total = 0;
        for (Liaison l : etapes) {
            if (l instanceof Remontee) {
                total += l.getDenivele();
            }
        }
        return total;
    }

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
