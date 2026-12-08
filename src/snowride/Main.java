package snowride;

import snowride.controleur.ControleurStation;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.vue.MenuConsole;

/**
 * Point d'entrée de la version console de SnowRide.
 * Charge le domaine d'exemple puis lance le menu.
 */
public class Main {
    /** Crée le contrôleur avec le domaine d'exemple et lance le menu console. */
    public static void main(String[] args) {
        try {
            var domaine = DomaineExemple.creer();
            new MenuConsole(new ControleurStation(domaine)).lancer();
        } catch (DonneesInvalidesException e) {
            System.err.println("Impossible de charger le domaine : " + e.getMessage());
        }
    }
}