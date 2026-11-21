package snowride.modele;

import java.util.Objects;

public class Equipement {
    private final String id;
    private final String nom;
    private final CategorieEquipement categorie;
    private final Point point;
    private boolean disponible;


    public Equipement(String id, String nom, CategorieEquipement categorie, Point point) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant d'un équipement ne peut pas être vide");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'équipement " + id + " ne peut pas être vide");
        }
        if (categorie == null) {
            throw new IllegalArgumentException("L'équipement " + id + " doit avoir une catégorie");
        }
        if (point == null) {
            throw new IllegalArgumentException("L'équipement " + id + " doit être rattaché à un point");
        }
        this.id = id.trim();
        this.nom = nom.trim();
        this.categorie = categorie;
        this.point = point;
        this.disponible = true;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public CategorieEquipement getCategorie() {
        return categorie;
    }

    public Point getPoint() {
        return point;
    }

    public boolean estDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipement)) return false;
        return id.equals(((Equipement) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nom + " (" + categorie + ", " + (disponible ? "disponible" : "indisponible") + ")";
    }
}
