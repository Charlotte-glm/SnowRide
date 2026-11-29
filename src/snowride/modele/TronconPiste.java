package snowride.modele;

import snowride.modele.algo.CriteresRecherche;

public class TronconPiste extends Liaison {
    private final Piste piste;


    public TronconPiste(String id, Piste piste, Point depart, Point arrivee, int longueur, double duree) {
        super(id, depart, arrivee, longueur, duree);
        if (piste == null) {
            throw new IllegalArgumentException("Le tronçon " + id + " doit appartenir à une piste");
        }
        if (depart.getAltitude() <= arrivee.getAltitude()) {
            throw new IllegalArgumentException("Le tronçon " + id + " de la piste " + piste.getId()
                    + " ne descend pas (départ " + depart.getAltitude()
                    + " m, arrivée " + arrivee.getAltitude() + " m)");
        }
        this.piste = piste;
    }

    public Piste getPiste() {
        return piste;
    }


    public Niveau getNiveau() {
        return piste.getNiveau();
    }

    @Override
    public String getNom() {
        return piste.getNom();
    }

    @Override
    public boolean estOuverte() {
        return piste.estOuverte();
    }

    @Override
    public String getDescriptionType() {
        return piste.getDescriptionType();
    }

    @Override
    public boolean estAutorisee(CriteresRecherche criteres) {
        return estOuverte()
                && getNiveau().estAccessiblePour(criteres.getNiveauMax())
                && !criteres.estEvitee(piste.getId());
    }
}
