package snowride.modele;

/**
 * Les sortes de remontées (téléski, télésiège...).
 * L'usager peut exclure un type entier dans sa recherche.
 */
public enum TypeRemontee {
    TELESKI("Téléski"),
    TELESIEGE("Télésiège"),
    TELECABINE("Télécabine"),
    TELEPHERIQUE("Téléphérique"),
    TAPIS("Tapis roulant");

    private final String libelle;

    TypeRemontee(String libelle) {
        this.libelle = libelle;
    }

    /** Nom affiché, par exemple "Télésiège". */
    public String getLibelle() {
        return libelle;
    }

    /**
     * Retrouve le type à partir du texte lu dans un fichier CSV
     * (sans tenir compte des majuscules).
     * Lance une exception si le type n'existe pas.
     */
    public static TypeRemontee depuisTexte(String texte) {
        if (texte != null) {
            for (TypeRemontee t : values()) {
                if (t.name().equalsIgnoreCase(texte.trim())) {
                    return t;
                }
            }
        }
        throw new IllegalArgumentException("Type de remontée inconnu : " + texte);
    }

    @Override
    public String toString() {
        return libelle;
    }
}