package snowride.modele;

/**
 * Les sortes d'équipements qu'on peut trouver à un point
 * (salle hors-sac, sanitaires, restaurant...).
 */
public enum CategorieEquipement {
    SALLE_HORS_SAC("Salle hors-sac"),
    SANITAIRES("Sanitaires"),
    RESTAURANT("Restaurant"),
    POSTE_SECOURS("Poste de secours"),
    AUTRE("Autre");

    private final String libelle;

    CategorieEquipement(String libelle) {
        this.libelle = libelle;
    }

    /** Nom affiché, par exemple "Poste de secours". */
    public String getLibelle() {
        return libelle;
    }

    /**
     * Retrouve la catégorie à partir du texte lu dans un fichier CSV
     * (sans tenir compte des majuscules).
     * Lance une exception si la catégorie n'existe pas.
     */
    public static CategorieEquipement depuisTexte(String texte) {
        if (texte != null) {
            for (CategorieEquipement c : values()) {
                if (c.name().equalsIgnoreCase(texte.trim())) {
                    return c;
                }
            }
        }
        throw new IllegalArgumentException("Catégorie d'équipement inconnue : " + texte);
    }

    @Override
    public String toString() {
        return libelle;
    }
}