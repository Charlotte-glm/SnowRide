package snowride;

import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.exceptions.AucunItineraireException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Equipement;
import snowride.modele.Installation;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.algo.FlotMaximal;
import snowride.modele.Niveau;
import snowride.modele.TypeRemontee;
import snowride.modele.algo.Critere;
import snowride.modele.algo.CriteresRecherche;
import snowride.modele.algo.Dijkstra;
import snowride.modele.algo.Accessibilite;

import java.util.Set;


public class Demonstration {

    public static void main(String[] args) {
        try {
            DomaineSkiable domaine = DomaineExemple.creer();
            System.out.println("Domaine chargé : " + domaine);
            System.out.println();

            System.out.println("=== Listes d'adjacence (successeurs de chaque point) ===");
            afficherGraphe(domaine);

            // Tests de Dijkstra
            testerItineraires(domaine);

            // Tests de l'accessibilité (étude des fermetures)
            testerAccessibilite(domaine);

            // Test du flot maximal
            Point village = domaine.getPoint("V");
            Point sommet = domaine.getPoint("S");
            System.out.println();
            System.out.println("=== Flot maximal Village -> Sommet ===");
            afficherFlot(domaine, new FlotMaximal(domaine, village, sommet));

            Remontee r2 = (Remontee) domaine.getInstallation("R2");
            r2.setCapacite(2400);
            System.out.println();
            System.out.println("=== Stratégie : R2 passe à 2400 skieurs/h ===");
            afficherFlot(domaine, new FlotMaximal(domaine, village, sommet));
            r2.setCapacite(1200);

            // Test H3 : fermer une piste ferme tous ses tronçons
            System.out.println();
            System.out.println("=== Test : fermeture de la piste P6 ===");
            Installation p6 = domaine.getInstallation("P6");
            p6.fermer();
            System.out.println(p6);
            System.out.println("Tronçon P6-1 : " + domaine.getLiaison("P6-1"));

        } catch (DonneesInvalidesException e) {
            System.out.println("Erreur dans les données du domaine : " + e.getMessage());
        } catch (ElementIntrouvableException e) {
            System.out.println("Élément introuvable : " + e.getMessage());
        }
    }


    private static void afficherGraphe(DomaineSkiable domaine) {
        for (Point p : domaine.getPoints()) {
            System.out.println(p + " :");
            for (Liaison l : domaine.getSuccesseurs(p)) {
                System.out.println("   -> " + l);
            }
            for (Equipement e : p.getEquipements()) {
                System.out.println("   [équipement] " + e);
            }
        }
    }


    private static void afficherFlot(DomaineSkiable domaine, FlotMaximal flot) {
        if (flot.estIllimite()) {
            System.out.println("Flot illimité : on peut rejoindre le puits sans remontée.");
            return;
        }
        System.out.println("Flot maximal : " + flot.getValeur() + " skieurs/h");
        for (Remontee r : domaine.getRemontees()) {
            System.out.printf("   %s %-24s %4d / %4d skieurs/h  (%3.0f %%)%n",
                    r.getId(), r.getNom(), flot.getFlux(r), r.getCapacite(),
                    flot.getTauxSaturation(r) * 100);
        }
        System.out.print("Goulots (coupe minimale) :");
        for (Remontee r : flot.getCoupeMinimale()) {
            System.out.print(" " + r.getId() + " " + r.getNom());
        }
        System.out.println();
    }
    private static void testerItineraires(DomaineSkiable domaine) throws ElementIntrouvableException {
        Point sommet = domaine.getPoint("S");
        Point village = domaine.getPoint("V");
        Point col = domaine.getPoint("L");

        System.out.println();
        System.out.println("=== Sommet -> Village, le plus rapide (attendu : P4 + P1 = 9 min) ===");
        afficherItineraire(domaine, sommet, village, new CriteresRecherche(Critere.DUREE));

        System.out.println();
        System.out.println("=== Sommet -> Village, pistes bleues max (attendu : P6 + P7 + P3 = 13 min) ===");
        CriteresRecherche bleues = new CriteresRecherche(Critere.DUREE);
        bleues.setNiveauMax(Niveau.BLEUE);
        afficherItineraire(domaine, sommet, village, bleues);

        System.out.println();
        System.out.println("=== Sommet -> Village en évitant P4 (attendu : P5 + P1 = 11 min) ===");
        CriteresRecherche sansP4 = new CriteresRecherche(Critere.DUREE);
        sansP4.eviter("P4");
        afficherItineraire(domaine, sommet, village, sansP4);

        System.out.println();
        System.out.println("=== Col -> Sommet sans télésiège (attendu : aucun itinéraire) ===");
        CriteresRecherche sansTelesiege = new CriteresRecherche(Critere.NB_REMONTEES);
        sansTelesiege.exclureType(TypeRemontee.TELESIEGE);
        afficherItineraire(domaine, col, sommet, sansTelesiege);
    }


    private static void afficherItineraire(DomaineSkiable domaine, Point depart, Point arrivee,
                                           CriteresRecherche criteres) {
        try {
            System.out.println(Dijkstra.rechercher(domaine, depart, arrivee, criteres));
        } catch (AucunItineraireException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void testerAccessibilite(DomaineSkiable domaine) throws ElementIntrouvableException {
        Point village = domaine.getPoint("V");

        System.out.println();
        System.out.println("=== Accessibilité depuis le Village ===");
        System.out.println("Avant fermeture : " + noms(Accessibilite.pointsAccessibles(domaine, village)));

        Installation r1 = domaine.getInstallation("R1");
        System.out.println("Si on ferme R1, points perdus (attendu : Plateau, Sommet) : "
                + noms(Accessibilite.pointsPerdus(domaine, village, r1)));

        Installation p7 = domaine.getInstallation("P7");
        System.out.println("Si on ferme P7, points perdus (attendu : aucun) : "
                + noms(Accessibilite.pointsPerdus(domaine, village, p7)));

        System.out.println("R1 est-elle toujours ouverte ? " + r1.estOuverte() + " (la simulation ne ferme rien)");
    }


    private static String noms(Set<Point> points) {
        if (points.isEmpty()) {
            return "aucun";
        }
        StringBuilder sb = new StringBuilder();
        for (Point p : points) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(p.getNom());
        }
        return sb.toString();
    }
}