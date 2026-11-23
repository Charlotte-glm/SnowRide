package snowride.modele;

public class Remontee extends Liaison implements Installation {
    private final String nom;
    private final TypeRemontee type;
    private boolean ouverte;


    public Remontee(String id, String nom, Point depart, Point arrivee,
                    TypeRemontee type, int longueur, double duree) {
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
        this.nom = nom.trim();
        this.type = type;
        this.ouverte = true;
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
}
