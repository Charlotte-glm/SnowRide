package snowride.modele.domaines;

import snowride.modele.Liaison;
import snowride.modele.Remontee;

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


    public double poids(Liaison l) {
        return switch (this) {
            case DUREE -> l.getDuree();
            case LONGUEUR -> l.getLongueur();
            case NB_REMONTEES -> (l instanceof Remontee) ? 1 : 0;
        };
    }

    @Override
    public String toString() {
        return libelle;
    }
}

