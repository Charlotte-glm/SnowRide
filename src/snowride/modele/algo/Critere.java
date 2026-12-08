package snowride.modele.algo;

/**
 * Ce que l'usager veut minimiser dans sa recherche d'itinéraire :
 * la durée, la longueur ou le nombre de remontées.
 * Selon le critère, Dijkstra n'utilise pas le même poids sur les arcs.
 */
public enum Critere {
    DUREE("Le plus rapide"),
    LONGUEUR("Le plus court"),
    NB_REMONTEES("Le moins de remontées");

    private final String libelle;

    Critere(String libelle) {
        this.libelle = libelle;
    }

    /** Texte affiché dans les menus, par exemple "Le plus rapide". */
    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}