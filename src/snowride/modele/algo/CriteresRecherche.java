package snowride.modele.algo;

import snowride.modele.Niveau;
import snowride.modele.TypeRemontee;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Toutes les préférences de l'usager pour une recherche :
 * le critère à minimiser, le niveau max des pistes, les types de remontées
 * exclus et les pistes ou remontées à éviter.
 * Les derniers réglages (nombre de descentes, durée max, retour au départ...)
 * servent seulement au parcours de glisse.
 * Ces filtres définissent le sous-graphe partiel dans lequel on cherche :
 * une liaison qui ne les respecte pas est ignorée (voir Liaison.estAutorisee).
 */
public class CriteresRecherche {
    private final Critere critere;
    private Niveau niveauMax = Niveau.NOIRE;
    private final Set<TypeRemontee> typesExclus = EnumSet.noneOf(TypeRemontee.class);
    private final Set<String> liaisonsEvitees = new HashSet<>();
    private int nbDescentes = 1;
    private int longueurMinDescente;
    private double dureeMax = Double.POSITIVE_INFINITY;
    private boolean retourAuDepart = false;

    /** Crée des critères sans filtre : toutes les pistes (jusqu'à noire) et toutes les remontées. */
    public CriteresRecherche(Critere critere) {
        if (critere == null) {
            throw new IllegalArgumentException("Un critère de recherche est obligatoire");
        }
        this.critere = critere;
    }

    public Critere getCritere() {
        return critere;
    }

    /** Niveau de piste le plus difficile accepté (noire par défaut). */
    public Niveau getNiveauMax() {
        return niveauMax;
    }

    /** Change le niveau max, par exemple BLEUE pour un débutant. */
    public void setNiveauMax(Niveau niveauMax) {
        if (niveauMax == null) {
            throw new IllegalArgumentException("Le niveau maximal ne peut pas être absent");
        }
        this.niveauMax = niveauMax;
    }

    /** Interdit tout un type de remontée (par exemple les téléskis). */
    public void exclureType(TypeRemontee type) {
        typesExclus.add(type);
    }

    /** Vrai si ce type de remontée a été exclu. */
    public boolean estExclu(TypeRemontee type) {
        return typesExclus.contains(type);
    }

    public Set<TypeRemontee> getTypesExclus() {
        return Collections.unmodifiableSet(typesExclus);
    }

    /** Ajoute une piste ou une remontée à éviter, par son identifiant. */
    public void eviter(String id) {
        liaisonsEvitees.add(id.trim());
    }

    /** Vrai si l'usager veut éviter cette piste ou remontée. */
    public boolean estEvitee(String id) {
        return liaisonsEvitees.contains(id);
    }

    public Set<String> getLiaisonsEvitees() {
        return Collections.unmodifiableSet(liaisonsEvitees);
    }

    /** Nombre de descentes voulu pour le parcours de glisse (1 par défaut). */
    public int getNbDescentes() {
        return nbDescentes;
    }

    /** Change le nombre de descentes, il en faut au moins une. */
    public void setNbDescentes(int nbDescentes) {
        if (nbDescentes < 1) {
            throw new IllegalArgumentException("Il faut au moins une descente");
        }
        this.nbDescentes = nbDescentes;
    }

    /** Durée maximale du parcours de glisse en minutes (infinie par défaut). */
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

    /** Fixe la durée maximale en minutes, elle doit être positive. */
    public void setDureeMax(double dureeMax) {
        if (!(dureeMax > 0)) {
            throw new IllegalArgumentException("La durée maximale doit être positive");
        }
        this.dureeMax = dureeMax;
    }

    /** Vrai si le parcours de glisse doit finir à son point de départ. */
    public boolean isRetourAuDepart() {
        return retourAuDepart;
    }

    public void setRetourAuDepart(boolean retourAuDepart) {
        this.retourAuDepart = retourAuDepart;
    }
}