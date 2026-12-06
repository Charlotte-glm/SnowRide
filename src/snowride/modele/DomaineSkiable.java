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

public class DomaineSkiable {
    private final String nom;
    private final Map<String, Point> points = new LinkedHashMap<>();
    private final Map<String, Liaison> liaisons = new LinkedHashMap<>();
    private final Map<String, Installation> installations = new LinkedHashMap<>();
    private final Map<String, Equipement> equipements = new LinkedHashMap<>();


    private final Map<Point, List<Liaison>> successeurs = new HashMap<>();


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


    public void ajouterPoint(Point point) throws DonneesInvalidesException {
        if (points.containsKey(point.getId())) {
            throw new DonneesInvalidesException("Identifiant de point en double : " + point.getId());
        }
        points.put(point.getId(), point);
        successeurs.put(point, new ArrayList<>());
    }

    public void ajouterPiste(Piste piste) throws DonneesInvalidesException {
        if (installations.containsKey(piste.getId())) {
            throw new DonneesInvalidesException("Identifiant de piste ou remontée en double : " + piste.getId());
        }
        installations.put(piste.getId(), piste);
    }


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
        successeurs.get(liaison.getDepart()).add(liaison);
    }


    public void ajouterEquipement(Equipement equipement) throws DonneesInvalidesException {
        if (equipements.containsKey(equipement.getId())) {
            throw new DonneesInvalidesException("Identifiant d'équipement en double : " + equipement.getId());
        }
        verifierAppartenance(equipement.getPoint(), equipement.getId());
        equipements.put(equipement.getId(), equipement);
        equipement.getPoint().ajouterEquipement(equipement);
    }


    private void verifierAppartenance(Point point, String idElement) throws DonneesInvalidesException {
        if (points.get(point.getId()) != point) {
            throw new DonneesInvalidesException("L'élément " + idElement
                    + " fait référence au point inconnu " + point.getId());
        }
    }

    // ---------------- Accès aux éléments ----------------


    public Point getPoint(String id) throws ElementIntrouvableException {
        Point p = (id == null) ? null : points.get(id.trim());
        if (p == null) {
            throw new ElementIntrouvableException("Point inconnu : " + id);
        }
        return p;
    }


    public Liaison getLiaison(String id) throws ElementIntrouvableException {
        Liaison l = (id == null) ? null : liaisons.get(id.trim());
        if (l == null) {
            throw new ElementIntrouvableException("Piste ou remontée inconnue : " + id);
        }
        return l;
    }

    public Installation getInstallation(String id) throws ElementIntrouvableException {
        Installation i = (id == null) ? null : installations.get(id.trim());
        if (i == null) {
            throw new ElementIntrouvableException("Piste ou remontée inconnue : " + id);
        }
        return i;
    }


    public Collection<Installation> getInstallations() {
        return Collections.unmodifiableCollection(installations.values());
    }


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


    public List<Liaison> getSuccesseurs(Point point) {
        List<Liaison> liste = successeurs.get(point);
        return (liste == null) ? Collections.emptyList() : Collections.unmodifiableList(liste);
    }

    public List<Piste> getPistes() {
        List<Piste> resultat = new ArrayList<>();
        for (Installation i : installations.values()) {
            if (i instanceof Piste) {
                resultat.add((Piste) i);
            }
        }
        return resultat;
    }

    public List<Remontee> getRemontees() {
        List<Remontee> resultat = new ArrayList<>();
        for (Installation i : installations.values()) {
            if (i instanceof Remontee) {
                resultat.add((Remontee) i);
            }
        }
        return resultat;
    }


    public List<Installation> getInstallationsParEtat(boolean ouvertes) {
        List<Installation> resultat = new ArrayList<>();
        for (Installation i : installations.values()) {
            if (i.estOuverte() == ouvertes) {
                resultat.add(i);
            }
        }
        return resultat;
    }

    public List<Liaison> getLiaisonsOuvertes() {
        List<Liaison> resultat = new ArrayList<>();

        for (Liaison liaison : liaisons.values()) {
            if (liaison.estOuverte()) {
                resultat.add(liaison);
            }
        }

        return resultat;
    }

    public int getNbPoints() {
        return points.size();
    }

    public int getNbLiaisons() {
        return liaisons.size();
    }

    @Override
    public String toString() {
        return nom + " (" + points.size() + " points, " + getPistes().size() + " pistes, "
                + getRemontees().size() + " remontées)";
    }
}
