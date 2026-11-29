package snowride.modele;

import java.util.Objects;
import snowride.modele.algo.Critere;
import snowride.modele.algo.CriteresRecherche;

public abstract class Liaison {
    private final String id;
    private final Point depart;
    private final Point arrivee;
    private final int longueur;
    private final double duree;


    protected Liaison(String id, Point depart, Point arrivee, int longueur, double duree) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant d'une liaison ne peut pas être vide");
        }
        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("La liaison " + id + " doit avoir un départ et une arrivée");
        }
        if (depart.equals(arrivee)) {
            throw new IllegalArgumentException("La liaison " + id + " relie un point à lui-même");
        }
        if (longueur <= 0) {
            throw new IllegalArgumentException("Longueur nulle ou négative pour la liaison " + id);
        }
        if (duree <= 0) {
            throw new IllegalArgumentException("Durée nulle ou négative pour la liaison " + id);
        }
        this.id = id.trim();
        this.depart = depart;
        this.arrivee = arrivee;
        this.longueur = longueur;
        this.duree = duree;
    }

    public String getId() {
        return id;
    }

    public Point getDepart() {
        return depart;
    }

    public Point getArrivee() {
        return arrivee;
    }

    public int getLongueur() {
        return longueur;
    }

    public double getDuree() {
        return duree;
    }


    public int getDenivele() {
        return Math.abs(depart.getAltitude() - arrivee.getAltitude());
    }


    public abstract String getNom();


    public abstract boolean estOuverte();


    public abstract String getDescriptionType();

    public double getPoids(Critere critere) {
        return switch (critere) {
            case DUREE -> duree;
            case LONGUEUR -> longueur;
            case NB_REMONTEES -> compterRemontee();
        };
    }


    protected int compterRemontee() {
        return 0;
    }


    public abstract boolean estAutorisee(CriteresRecherche criteres);

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Liaison)) return false;
        return id.equals(((Liaison) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s %s [%s] : %s -> %s, %d m, %.0f min, %s",
                id, getNom(), getDescriptionType(), depart.getNom(), arrivee.getNom(),
                longueur, duree, estOuverte() ? "ouverte" : "FERMÉE");
    }
}
