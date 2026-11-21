package snowride.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Point {
    private final String id;
    private final String nom;
    private final int altitude;
    private final List<Equipement> equipements = new ArrayList<>();


    public Point(String id, String nom, int altitude) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant d'un point ne peut pas être vide");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du point " + id + " ne peut pas être vide");
        }
        if (altitude < 0) {
            throw new IllegalArgumentException("Altitude négative pour le point " + id);
        }
        this.id = id.trim();
        this.nom = nom.trim();
        this.altitude = altitude;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getAltitude() {
        return altitude;
    }


    public List<Equipement> getEquipements() {
        return Collections.unmodifiableList(equipements);
    }


    void ajouterEquipement(Equipement equipement) {
        equipements.add(equipement);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point)) return false;
        return id.equals(((Point) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nom + " (" + altitude + " m)";
    }
}
