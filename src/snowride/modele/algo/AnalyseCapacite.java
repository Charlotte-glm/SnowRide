package snowride.modele.algo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Piste;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.TronconPiste;

/** Calcule la charge horaire des remontées et prépare des scénarios de capacité. */
public final class AnalyseCapacite {
    // classe utilitaire : que des méthodes static, on ne crée pas d'objet
    private AnalyseCapacite() {
    }

    /** Demande horaire entre deux points du domaine. */
    public record GroupeSkieurs(Point depart, Point arrivee, int nombre) {
    }

    /** Charge estimée d'une remontée et capacité horaire pour le même scénario. */
    public record Charge(String id, String nom, boolean ouverte, long skieurs, int capacite) {
        /** Renvoie la charge en pourcentage de la capacité. */
        public double pourcentage() {
            return 100.0 * skieurs / capacite;
        }
    }

    /** Résultat de l'affectation des groupes aux itinéraires de durée minimale. */
    public record Bilan(List<Charge> charges, List<GroupeSkieurs> groupesSansItineraire) {
        // on copie les listes pour que le bilan ne puisse plus être modifié
        public Bilan {
            charges = List.copyOf(charges);
            groupesSansItineraire = List.copyOf(groupesSansItineraire);
        }
    }

    /**
     * Affecte chaque groupe à son itinéraire ouvert le plus rapide et additionne
     * les passages prévus pour chaque remontée.
     */
    public static Bilan calculerCharges(DomaineSkiable domaine, List<GroupeSkieurs> groupes) {
        Map<String, Long> passages = new HashMap<>();
        List<GroupeSkieurs> sansItineraire = new ArrayList<>();
        CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
        for (GroupeSkieurs groupe : groupes) {
            try {
                Itineraire trajet = Dijkstra.rechercher(domaine, groupe.depart(), groupe.arrivee(), criteres);
                for (Liaison liaison : trajet.getEtapes()) {
                    if (liaison instanceof Remontee) {
                        passages.merge(liaison.getId(), (long) groupe.nombre(), Long::sum);
                    }
                }
            } catch (AucunItineraireException e) {
                sansItineraire.add(groupe);
            }
        }

        List<Charge> charges = domaine.getRemontees().stream().map(r -> new Charge(
                r.getId(), r.getNom(), r.estOuverte(), passages.getOrDefault(r.getId(), 0L), r.getCapacite()
        )).toList();
        return new Bilan(charges, sansItineraire);
    }

    /**
     * Construit un graphe de simulation avec une nouvelle capacité ou une remontée parallèle.
     * Les pistes, remontées et états du domaine utilisé par la console sont préservés.
     */
    public static DomaineSkiable simuler(DomaineSkiable domaine, Remontee cible, int capacite, boolean parallele)
            throws DonneesInvalidesException {
        if (capacite <= 0) {
            throw new IllegalArgumentException("La capacité doit être strictement positive.");
        }
        DomaineSkiable scenario = new DomaineSkiable(domaine.getNom());
        for (Point point : domaine.getPoints()) {
            scenario.ajouterPoint(point);
        }
        Map<Piste, Piste> pistes = new HashMap<>();
        Set<String> identifiants = new HashSet<>();
        for (Piste piste : domaine.getPistes()) {
            Piste copie = new Piste(piste.getId(), piste.getNom(), piste.getNiveau());
            if (!piste.estOuverte()) {
                copie.fermer();
            }
            scenario.ajouterPiste(copie);
            pistes.put(piste, copie);
            identifiants.add(piste.getId());
        }
        for (Liaison liaison : domaine.getLiaisons()) {
            identifiants.add(liaison.getId());
            if (liaison instanceof Remontee remontee) {
                int nouvelle = !parallele && remontee == cible ? capacite : remontee.getCapacite();
                Remontee copie = copierRemontee(remontee, remontee.getId(), remontee.getNom(), nouvelle);
                if (!remontee.estOuverte()) {
                    copie.fermer();
                }
                scenario.ajouterLiaison(copie);
            } else if (liaison instanceof TronconPiste troncon) {
                scenario.ajouterLiaison(new TronconPiste(troncon.getId(), pistes.get(troncon.getPiste()),
                        troncon.getDepart(), troncon.getArrivee(), troncon.getLongueur(), troncon.getDuree()));
            }
        }
        if (parallele) {
            String id = cible.getId() + "bis";
            int suffixe = 2;
            while (identifiants.contains(id)) {
                id = cible.getId() + "bis" + suffixe++;
            }
            scenario.ajouterLiaison(copierRemontee(cible, id, cible.getNom() + " (ligne parallèle)", capacite));
        }
        return scenario;
    }

    /** Crée une copie de la remontée avec un autre identifiant, nom ou capacité. */
    private static Remontee copierRemontee(Remontee remontee, String id, String nom, int capacite) {
        return new Remontee(id, nom, remontee.getDepart(), remontee.getArrivee(), remontee.getType(),
                remontee.getLongueur(), remontee.getDuree(), capacite);
    }
}