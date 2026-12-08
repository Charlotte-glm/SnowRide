package snowride.modele;

/**
 * Le niveau de difficulté d'une piste, de la plus facile à la plus dure.
 * L'ordre des valeurs compte : il sert à comparer les niveaux.
 */
public enum Niveau {
    VERTE("Verte"),
    BLEUE("Bleue"),
    ROUGE("Rouge"),
    NOIRE("Noire");

    private final String libelle;

    Niveau(String libelle) {
        this.libelle = libelle;
    }

    /** Nom affiché, par exemple "Rouge". */
    public String getLibelle() {
        return libelle;
    }

    /**
     * Vrai si ce niveau n'est pas plus dur que le niveau max de l'usager.
     * Exemple : une bleue est accessible pour quelqu'un qui accepte les rouges.
     */
    public boolean estAccessiblePour(Niveau niveauMax) {
        // compareTo compare la position dans l'enum : VERTE < BLEUE < ROUGE < NOIRE
        return this.compareTo(niveauMax) <= 0;
    }

    /**
     * Retrouve le niveau à partir du texte lu dans un fichier CSV
     * (sans tenir compte des majuscules).
     * Lance une exception si le niveau n'existe pas.
     */
    public static Niveau depuisTexte(String texte) {
        if (texte != null) {
            for (Niveau n : values()) {
                if (n.name().equalsIgnoreCase(texte.trim())) {
                    return n;
                }
            }
        }
        throw new IllegalArgumentException("Niveau de piste inconnu : " + texte);
    }

    @Override
    public String toString() {
        return libelle;
    }
}