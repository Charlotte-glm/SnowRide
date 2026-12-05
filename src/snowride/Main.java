package snowride;

import snowride.controleur.ControleurStation;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.vue.MenuConsole;

public class Main {
    public static void main(String[] args) {
        try {
            var domaine = DomaineExemple.creer();
            new MenuConsole(new ControleurStation(domaine)).lancer();
        } catch (DonneesInvalidesException e) {
            System.err.println("Impossible de charger le domaine : " + e.getMessage());
        }
    }
}
