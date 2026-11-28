package snowride;

import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Equipement;
import snowride.modele.Installation;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.domaines.FlotMaximal;


public class Main {

    public static void main(String[] args) {
        try {
            DomaineSkiable domaine = DomaineExemple.creer();
            System.out.println("Domaine chargé : " + domaine);
            System.out.println();

            System.out.println("=== Listes d'adjacence (successeurs de chaque point) ===");
            afficherGraphe(domaine);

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
            r2.setCapacite(1800);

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
}