package snowride.modele;

import java.util.Objects;
import snowride.modele.algo.Critere;
import snowride.modele.algo.CriteresRecherche;

/**
 * Un arc du graphe : on va d'un point de départ à un point d'arrivée.
 * C'est la classe mère commune aux tronçons de piste et aux remontées,
 * c'est ce que les algorithmes (Dijkstra, accessibilité...) parcourent.
 * La longueur est en mètres et la durée en minutes.
 */
public abstract class Liaison {
    private final String id;
    private final Point depart;
    private final Point arrivee;
    private final int longueur;
    private final double duree;

    /**
     * Crée une liaison en vérifiant les données : départ et arrivée
     * différents, longueur et durée strictement positives.
     */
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

    /** Longueur en mètres. */
    public int getLongueur() {
        return longueur;
    }

    /** Durée en minutes. */
    public double getDuree() {
        return duree;
    }

    /** Différence d'altitude entre le départ et l'arrivée, toujours positive. */
    public int getDenivele() {
        return Math.abs(depart.getAltitude() - arrivee.getAltitude());
    }

    /** Nom affiché (le nom de la piste ou de la remontée). */
    public abstract String getNom();

    /** Vrai si la liaison est ouverte. */
    public abstract boolean estOuverte();

    /** Type en texte, par exemple "Piste rouge" ou "Télésiège". */
    public abstract String getDescriptionType();

    /**
     * Poids de l'arc selon le critère choisi par l'usager :
     * la durée, la longueur, ou 1 par remontée.
     * C'est cette valeur que Dijkstra additionne.
     */
    public double getPoids(Critere critere) {
        return switch (critere) {
            case DUREE -> duree;
            case LONGUEUR -> longueur;
            case NB_REMONTEES -> compterRemontee();
        };
    }

    /** Vaut 0 pour une piste ; la classe Remontee le redéfinit à 1. */
    protected int compterRemontee() {
        return 0;
    }

    /**
     * Vrai si l'usager a le droit d'emprunter cette liaison avec ses critères
     * (ouverte, niveau pas trop difficile, pas dans les éléments à éviter...).
     * Chaque sous-classe a ses propres règles.
     */
    public abstract boolean estAutorisee(CriteresRecherche criteres);

    // deux liaisons sont égales si elles ont le même identifiant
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