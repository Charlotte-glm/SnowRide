package snowride.modele;

import snowride.modele.algo.CriteresRecherche;

/**
 * Une remontée mécanique (téléski, télésiège...).
 * Dans le graphe, c'est un arc qui monte d'un point bas vers un point haut.
 * Elle a une capacité en skieurs par heure, utilisée pour le flot maximal.
 */
public class Remontee extends Liaison implements Installation {
    private final String nom;
    private final TypeRemontee type;
    private boolean ouverte;
    private int capacite;

    /**
     * Crée une remontée, ouverte au départ.
     * Refuse une remontée qui ne monte pas ou dont la capacité est nulle.
     *
     * @param duree    durée de la montée en minutes
     * @param capacite nombre de skieurs par heure
     */
    public Remontee(String id, String nom, Point depart, Point arrivee,
                    TypeRemontee type, int longueur, double duree, int capacite) {
        super(id, depart, arrivee, longueur, duree);
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la remontée " + id + " ne peut pas être vide");
        }
        if (type == null) {
            throw new IllegalArgumentException("La remontée " + id + " doit avoir un type");
        }
        // une remontée doit forcément monter, sinon le fichier du domaine est faux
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

    /** Vérifie que la capacité est positive (utilisé aussi par setCapacite). */
    private static void verifierCapacite(int capacite, String id) {
        if (capacite <= 0) {
            throw new IllegalArgumentException("Capacité nulle ou négative pour la remontée " + id);
        }
    }

    /** Nombre de skieurs que la remontée peut monter en une heure. */
    public int getCapacite() {
        return capacite;
    }

    /** Change la capacité (doit rester positive). */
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

    /** Une remontée compte pour 1 dans le critère "moins de remontées". */
    @Override
    protected int compterRemontee() {
        return 1;
    }

    /**
     * Vrai si l'usager peut prendre cette remontée : elle est ouverte,
     * son type n'est pas exclu et il ne veut pas l'éviter.
     */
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