package snowride.modele;

import snowride.modele.algo.CriteresRecherche;

/**
 * Un morceau de piste entre deux points. Dans le graphe, c'est un arc qui descend.
 * Une piste peut passer par plusieurs points, donc elle est découpée en
 * plusieurs tronçons (P1-1, P1-2...). Le tronçon reprend le nom, le niveau
 * et l'état ouvert/fermé de sa piste.
 */
public class TronconPiste extends Liaison {
    private final Piste piste;

    /**
     * Crée un tronçon rattaché à sa piste.
     * Refuse un tronçon qui ne descend pas.
     */
    public TronconPiste(String id, Piste piste, Point depart, Point arrivee, int longueur, double duree) {
        super(id, depart, arrivee, longueur, duree);
        if (piste == null) {
            throw new IllegalArgumentException("Le tronçon " + id + " doit appartenir à une piste");
        }
        // une piste descend toujours, sinon le fichier du domaine est faux
        if (depart.getAltitude() <= arrivee.getAltitude()) {
            throw new IllegalArgumentException("Le tronçon " + id + " de la piste " + piste.getId()
                    + " ne descend pas (départ " + depart.getAltitude()
                    + " m, arrivée " + arrivee.getAltitude() + " m)");
        }
        this.piste = piste;
    }

    /** La piste à laquelle appartient ce tronçon. */
    public Piste getPiste() {
        return piste;
    }

    /** Niveau de la piste (verte, bleue, rouge, noire). */
    public Niveau getNiveau() {
        return piste.getNiveau();
    }

    @Override
    public String getNom() {
        return piste.getNom();
    }

    // si la piste est fermée, tous ses tronçons le sont aussi
    @Override
    public boolean estOuverte() {
        return piste.estOuverte();
    }

    @Override
    public String getDescriptionType() {
        return piste.getDescriptionType();
    }

    /**
     * Vrai si l'usager peut prendre ce tronçon : la piste est ouverte,
     * elle n'est pas plus difficile que son niveau max et il ne veut pas l'éviter.
     */
    @Override
    public boolean estAutorisee(CriteresRecherche criteres) {
        return estOuverte()
                && getNiveau().estAccessiblePour(criteres.getNiveauMax())
                && !criteres.estEvitee(piste.getId());
    }
}