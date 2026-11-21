package snowride.modele;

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


    public String getLibelle() {
        return libelle;
    }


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
