package snowride.modele.algo;


public enum Critere {
    DUREE("Le plus rapide"),
    LONGUEUR("Le plus court"),
    NB_REMONTEES("Le moins de remontées");

    private final String libelle;

    Critere(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}

