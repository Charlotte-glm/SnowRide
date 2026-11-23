package snowride;

import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Equipement;
import snowride.modele.Installation;
import snowride.modele.Liaison;
import snowride.modele.Point;


public class Main {

    public static void main(String[] args) {
        try {
            DomaineSkiable domaine = DomaineExemple.creer();
            System.out.println("Domaine chargé : " + domaine);
            System.out.println();

            System.out.println("=== Listes d'adjacence (successeurs de chaque point) ===");
            afficherGraphe(domaine);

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
}