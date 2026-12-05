package snowride.modele.algo;

import snowride.modele.Niveau;
import snowride.modele.TypeRemontee;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class CriteresRecherche {
    private final Critere critere;
    private Niveau niveauMax = Niveau.NOIRE;
    private final Set<TypeRemontee> typesExclus = EnumSet.noneOf(TypeRemontee.class);
    private final Set<String> liaisonsEvitees = new HashSet<>();
    private int nbDescentes = 1;
    private int longueurMinDescente;
    private double dureeMax = Double.POSITIVE_INFINITY;
    private boolean retourAuDepart = false;


    public CriteresRecherche(Critere critere) {
        if (critere == null) {
            throw new IllegalArgumentException("Un critère de recherche est obligatoire");
        }
        this.critere = critere;
    }

    public Critere getCritere() {
        return critere;
    }


    public Niveau getNiveauMax() {
        return niveauMax;
    }


    public void setNiveauMax(Niveau niveauMax) {
        if (niveauMax == null) {
            throw new IllegalArgumentException("Le niveau maximal ne peut pas être absent");
        }
        this.niveauMax = niveauMax;
    }


    public void exclureType(TypeRemontee type) {
        typesExclus.add(type);
    }


    public boolean estExclu(TypeRemontee type) {
        return typesExclus.contains(type);
    }

    public Set<TypeRemontee> getTypesExclus() {
        return Collections.unmodifiableSet(typesExclus);
    }


    public void eviter(String id) {
        liaisonsEvitees.add(id.trim());
    }


    public boolean estEvitee(String id) {
        return liaisonsEvitees.contains(id);
    }

    public Set<String> getLiaisonsEvitees() {
        return Collections.unmodifiableSet(liaisonsEvitees);
    }


    public int getNbDescentes() {
        return nbDescentes;
    }


    public void setNbDescentes(int nbDescentes) {
        if (nbDescentes < 1) {
            throw new IllegalArgumentException("Il faut au moins une descente");
        }
        this.nbDescentes = nbDescentes;
    }


    public double getDureeMax() {
        return dureeMax;
    }

    public int getLongueurMinDescente() {
        return longueurMinDescente;
    }

    /** Fixe la longueur minimale de chaque descente en mètres. Zéro désactive la limite. */
    public void setLongueurMinDescente(int longueurMinDescente) {
        if (longueurMinDescente < 0) {
            throw new IllegalArgumentException("La longueur minimale doit être positive ou nulle.");
        }
        this.longueurMinDescente = longueurMinDescente;
    }

    public void setDureeMax(double dureeMax) {
        if (!(dureeMax > 0)) {
            throw new IllegalArgumentException("La durée maximale doit être positive");
        }
        this.dureeMax = dureeMax;
    }

    public boolean isRetourAuDepart() {
        return retourAuDepart;
    }

    public void setRetourAuDepart(boolean retourAuDepart) {
        this.retourAuDepart = retourAuDepart;
    }
}
