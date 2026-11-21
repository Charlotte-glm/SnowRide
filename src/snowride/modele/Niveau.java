package snowride.modele;

public enum Niveau {
    VERTE("Verte"),
    BLEUE("Bleue"),
    ROUGE("Rouge"),
    NOIRE("Noire");

    private final String libelle;

    Niveau(String libelle) {
        this.libelle = libelle;
    }


    public String getLibelle() {
        return libelle;
    }


    public boolean estAccessiblePour(Niveau niveauMax) {
        return this.compareTo(niveauMax) <= 0;
    }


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
