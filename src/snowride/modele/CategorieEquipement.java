package snowride.modele;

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


    public String getLibelle() {
        return libelle;
    }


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
