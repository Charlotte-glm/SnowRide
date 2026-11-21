package snowride.modele;

public class Piste extends Liaison {
    private final Niveau niveau;


    public Piste(String id, String nom, Point depart, Point arrivee,
                 Niveau niveau, int longueur, double duree) {
        super(id, nom, depart, arrivee, longueur, duree);
        if (niveau == null) {
            throw new IllegalArgumentException("La piste " + id + " doit avoir un niveau");
        }
        if (depart.getAltitude() <= arrivee.getAltitude()) {
            throw new IllegalArgumentException("La piste " + id
                    + " ne descend pas (départ " + depart.getAltitude()
                    + " m, arrivée " + arrivee.getAltitude() + " m)");
        }
        this.niveau = niveau;
    }

    public Niveau getNiveau() {
        return niveau;
    }

    @Override
    public String getDescriptionType() {
        return "Piste " + niveau.getLibelle().toLowerCase();
    }
}


