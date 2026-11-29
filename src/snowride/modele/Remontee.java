package snowride.modele;

import snowride.modele.algo.CriteresRecherche;

public class Remontee extends Liaison implements Installation {
    private final String nom;
    private final TypeRemontee type;
    private boolean ouverte;
    private int capacite;


    public Remontee(String id, String nom, Point depart, Point arrivee,
                    TypeRemontee type, int longueur, double duree, int capacite) {
        super(id, depart, arrivee, longueur, duree);
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la remontée " + id + " ne peut pas être vide");
        }
        if (type == null) {
            throw new IllegalArgumentException("La remontée " + id + " doit avoir un type");
        }
        if (arrivee.getAltitude() <= depart.getAltitude()) {
            throw new IllegalArgumentException("La remontée " + id
                    + " ne monte pas (départ " + depart.getAltitude()
                    + " m, arrivée " + arrivee.getAltitude() + " m)");
        }
        verifierCapacite(capacite, id);
        this.nom = nom.trim();
        this.type = type;
        this.ouverte = true;
        this.capacite = capacite;
    }


    private static void verifierCapacite(int capacite, String id) {
        if (capacite <= 0) {
            throw new IllegalArgumentException("Capacité nulle ou négative pour la remontée " + id);
        }
    }


    public int getCapacite() {
        return capacite;
    }


    public void setCapacite(int capacite) {
        verifierCapacite(capacite, getId());
        this.capacite = capacite;
    }

    public TypeRemontee getType() {
        return type;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public String getDescriptionType() {
        return type.getLibelle();
    }

    @Override
    public boolean estOuverte() {
        return ouverte;
    }

    @Override
    public void ouvrir() {
        this.ouverte = true;
    }

    @Override
    public void fermer() {
        this.ouverte = false;
    }
    @Override
    protected int compterRemontee() {
        return 1;
    }

    @Override
    public boolean estAutorisee(CriteresRecherche criteres) {
        return estOuverte()
                && !criteres.estExclu(type)
                && !criteres.estEvitee(getId());
    }

    @Override
    public String toString() {
        return super.toString() + ", " + capacite + " skieurs/h";
    }
}
