package snowride.modele;

public class Remontee extends Liaison {
    private final TypeRemontee type;


    public Remontee(String id, String nom, Point depart, Point arrivee,
                    TypeRemontee type, int longueur, double duree) {
        super(id, nom, depart, arrivee, longueur, duree);
        if (type == null) {
            throw new IllegalArgumentException("La remontée " + id + " doit avoir un type");
        }
        if (arrivee.getAltitude() <= depart.getAltitude()) {
            throw new IllegalArgumentException("La remontée " + id
                    + " ne monte pas (départ " + depart.getAltitude()
                    + " m, arrivée " + arrivee.getAltitude() + " m)");
        }
        this.type = type;
    }

    public TypeRemontee getType() {
        return type;
    }

    @Override
    public String getDescriptionType() {
        return type.getLibelle();
    }
}
