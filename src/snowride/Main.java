package snowride;

import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.DomaineSkiable;
import snowride.modele.Equipement;
import snowride.modele.Liaison;
import snowride.modele.Point;

public class Main {
    public static void main(String[] args) {
        try {
            DomaineSkiable domaine = DomaineExemple.creer();
            System.out.println("Domaine chargé : " + domaine);
            System.out.println();

            System.out.println("=== Listes d'adjacence (successeurs de chaque point) ===");
            for (Point p : domaine.getPoints()) {
                System.out.println(p + " :");
                for (Liaison l : domaine.getSuccesseurs(p)) {
                    System.out.println("   -> " + l);
                }
                for (Equipement e : p.getEquipements()) {
                    System.out.println("   [équipement] " + e);
                }
            }
        } catch (DonneesInvalidesException e) {
            System.out.println("Erreur dans les données du domaine : " + e.getMessage());
        }
    }
}
