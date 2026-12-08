package snowride.modele;

import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Le domaine skiable complet : c'est le graphe orienté du projet.
 * Les points sont les sommets, les tronçons de piste et les remontées sont les arcs.
 * Le graphe est stocké avec des listes d'adjacence : pour chaque point,
 * on garde la liste des liaisons qui partent de lui (ses successeurs).
 * C'est ce que Dijkstra et le parcours en largeur utilisent.
 * On peut avoir plusieurs arcs entre deux mêmes points (multigraphe),
 * par exemple une piste et une remontée.
 */
public class DomaineSkiable {
    private final String nom;
    private final Map<String, Point> points = new LinkedHashMap<>();
    private final Map<String, Liaison> liaisons = new LinkedHashMap<>();
    private final Map<String, Installation> installations = new LinkedHashMap<>();
    private final Map<String, Equipement> equipements = new LinkedHashMap<>();

    // listes d'adjacence : pour chaque point, les liaisons qui partent de lui
    private final Map<Point, List<Liaison>> successeurs = new HashMap<>();

    /** Crée un domaine vide, il faut ensuite ajouter les points puis les liaisons. */
    public DomaineSkiable(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du domaine ne peut pas être vide");
        }
        this.nom = nom.trim();
    }

    public String getNom() {
        return nom;
    }

    // ---------------- Construction du domaine ----------------

    /** Ajoute un point (un sommet). Refuse un identifiant déjà utilisé. */
    public void ajouterPoint(Point point) throws DonneesInvalidesException {
        if (points.containsKey(point.getId())) {
            throw new DonneesInvalidesException("Identifiant de point en double : " + point.getId());
        }
        points.put(point.getId(), point);
        successeurs.put(point, new ArrayList<>());
    }

    /** Ajoute une piste, sans ses tronçons (ils sont ajoutés avec ajouterLiaison). */
    public void ajouterPiste(Piste piste) throws DonneesInvalidesException {
        if (installations.containsKey(piste.getId())) {
            throw new DonneesInvalidesException("Identifiant de piste ou remontée en double : " + piste.getId());
        }
        installations.put(piste.getId(), piste);
    }

    /**
     * Ajoute un arc (tronçon de piste ou remontée) dans le graphe.
     * Vérifie que l'identifiant est nouveau et que les deux points existent.
     * Un tronçon est aussi rangé dans sa piste, une remontée est aussi
     * enregistrée comme installation.
     */
    public void ajouterLiaison(Liaison liaison) throws DonneesInvalidesException {
        if (liaisons.containsKey(liaison.getId())) {
            throw new DonneesInvalidesException("Identifiant de liaison en double : " + liaison.getId());
        }
        verifierAppartenance(liaison.getDepart(), liaison.getId());
        verifierAppartenance(liaison.getArrivee(), liaison.getId());

        if (liaison instanceof TronconPiste) {
            Piste piste = ((TronconPiste) liaison).getPiste();
            if (installations.get(piste.getId()) != piste) {
                throw new DonneesInvalidesException("Le tronçon " + liaison.getId()
                        + " appartient à la piste inconnue " + piste.getId());
            }
            piste.ajouterTroncon((TronconPiste) liaison);
        } else if (liaison instanceof Remontee) {
            if (installations.containsKey(liaison.getId())) {
                throw new DonneesInvalidesException("Identifiant de piste ou remontée en double : " + liaison.getId());
            }
            installations.put(liaison.getId(), (Remontee) liaison);
        }

        liaisons.put(liaison.getId(), liaison);
        // l'arc est ajouté dans la liste des successeurs de son point de départ
        successeurs.get(liaison.getDepart()).add(liaison);
    }

    /** Ajoute un équipement et le range dans son point. Le point doit exister. */
    public void ajouterEquipement(Equipement equipement) throws DonneesInvalidesException {
        if (equipements.containsKey(equipement.getId())) {
            throw new DonneesInvalidesException("Identifiant d'équipement en double : " + equipement.getId());
        }
        verifierAppartenance(equipement.getPoint(), equipement.getId());
        equipements.put(equipement.getId(), equipement);
        equipement.getPoint().ajouterEquipement(equipement);
    }

    /** Vérifie que le point fait bien partie de ce domaine. */
    private void verifierAppartenance(Point point, String idElement) throws DonneesInvalidesException {
        if (points.get(point.getId()) != point) {
            throw new DonneesInvalidesException("L'élément " + idElement
                    + " fait référence au point inconnu " + point.getId());
        }
    }

    // ---------------- Accès aux éléments ----------------

    /** Cherche un point par son identifiant, exception s'il n'existe pas. */
    public Point getPoint(String id) throws ElementIntrouvableException {
        Point p = (id == null) ? null : points.get(id.trim());
        if (p == null) {
            throw new ElementIntrouvableException("Point inconnu : " + id);
        }
        return p;
    }

    /** Cherche une liaison (tronçon ou remontée) par son identifiant. */
    public Liaison getLiaison(String id) throws ElementIntrouvableException {
        Liaison l = (id == null) ? null : liaisons.get(id.trim());
        if (l == null) {
            throw new ElementIntrouvableException("Piste ou remontée inconnue : " + id);
        }
        return l;
    }

    /** Cherche une piste ou une remontée par son identifiant (pour l'ouvrir ou la fermer). */
    public Installation getInstallation(String id) throws ElementIntrouvableException {
        Installation i = (id == null) ? null : installations.get(id.trim());
        if (i == null) {
            throw new ElementIntrouvableException("Piste ou remontée inconnue : " + id);
        }
        return i;
    }

    /** Toutes les pistes et remontées (lecture seule). */
    public Collection<Installation> getInstallations() {
        return Collections.unmodifiableCollection(installations.values());
    }

    /** Cherche un équipement par son identifiant. */
    public Equipement getEquipement(String id) throws ElementIntrouvableException {
        Equipement e = (id == null) ? null : equipements.get(id.trim());
        if (e == null) {
            throw new ElementIntrouvableException("Équipement inconnu : " + id);
        }
        return e;
    }

    public Collection<Point> getPoints() {
        return Collections.unmodifiableCollection(points.values());
    }

    public Collection<Liaison> getLiaisons() {
        return Collections.unmodifiableCollection(liaisons.values());
    }

    public Collection<Equipement> getEquipements() {
        return Collections.unmodifiableCollection(equipements.values());
    }

    /**
     * Les liaisons qui partent d'un point (ses arcs sortants),
     * ouvertes ou fermées. Liste vide si le point est inconnu.
     */
    public List<Liaison> getSuccesseurs(Point point) {
        List<Liaison> liste = successeurs.get(point);
        return (liste == null) ? Collections.emptyList() : Collections.unmodifiableList(liste);
    }

    /** Seulement les pistes parmi les installations. */
    public List<Piste> getPistes() {
        List<Piste> resultat = new ArrayList<>();
        for (Installation i : installations.values()) {
            if (i instanceof Piste) {
                resultat.add((Piste) i);
            }
        }
        return resultat;
    }

    /** Seulement les remontées parmi les installations. */
    public List<Remontee> getRemontees() {
        List<Remontee> resultat = new ArrayList<>();
        for (Installation i : installations.values()) {
            if (i instanceof Remontee) {
                resultat.add((Remontee) i);
            }
        }
        return resultat;
    }

    /** Les installations ouvertes (si on passe true) ou fermées (si on passe false). */
    public List<Installation> getInstallationsParEtat(boolean ouvertes) {
        List<Installation> resultat = new ArrayList<>();
        for (Installation i : installations.values()) {
            if (i.estOuverte() == ouvertes) {
                resultat.add(i);
            }
        }
        return resultat;
    }

    /** Toutes les liaisons actuellement ouvertes. */
    public List<Liaison> getLiaisonsOuvertes() {
        List<Liaison> resultat = new ArrayList<>();

        for (Liaison liaison : liaisons.values()) {
            if (liaison.estOuverte()) {
                resultat.add(liaison);
            }
        }

        return resultat;
    }

    /** Nombre de sommets du graphe. */
    public int getNbPoints() {
        return points.size();
    }

    /** Nombre d'arcs du graphe. */
    public int getNbLiaisons() {
        return liaisons.size();
    }

    @Override
    public String toString() {
        return nom + " (" + points.size() + " points, " + getPistes().size() + " pistes, "
                + getRemontees().size() + " remontées)";
    }
}