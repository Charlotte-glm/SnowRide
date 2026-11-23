package snowride.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Piste implements Installation {
    private final String id;
    private final String nom;
    private final Niveau niveau;
    private boolean ouverte;
    private final List<TronconPiste> troncons = new ArrayList<>();


    public Piste(String id, String nom, Niveau niveau) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant d'une piste ne peut pas être vide");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la piste " + id + " ne peut pas être vide");
        }
        if (niveau == null) {
            throw new IllegalArgumentException("La piste " + id + " doit avoir un niveau");
        }
        this.id = id.trim();
        this.nom = nom.trim();
        this.niveau = niveau;
        this.ouverte = true;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNom() {
        return nom;
    }

    public Niveau getNiveau() {
        return niveau;
    }

    @Override
    public String getDescriptionType() {
        return "Piste " + niveau.getLibelle().toLowerCase();
    }

    @Override
    public boolean estOuverte() {
        return ouverte;
    }

    @Override
    public void ouvrir() {
        this.ouverte = true;
    }

    @Override
    public void fermer() {
        this.ouverte = false;
    }


    public List<TronconPiste> getTroncons() {
        return Collections.unmodifiableList(troncons);
    }


    public int getLongueurTotale() {
        int total = 0;
        for (TronconPiste t : troncons) {
            total += t.getLongueur();
        }
        return total;
    }


    void ajouterTroncon(TronconPiste troncon) {
        troncons.add(troncon);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piste)) return false;
        return id.equals(((Piste) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s %s [%s] : %d tronçon(s), %d m, %s",
                id, nom, getDescriptionType(), troncons.size(), getLongueurTotale(),
                ouverte ? "ouverte" : "FERMÉE");
    }
}


