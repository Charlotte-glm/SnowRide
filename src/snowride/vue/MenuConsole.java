package snowride.vue;

import java.util.Scanner;
import snowride.controleur.ControleurStation;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;

/** Menu console de consultation, de recherche et de sélection du domaine. */
public class MenuConsole {
    private final ControleurStation station;
    private final Scanner clavier = new Scanner(System.in);

    public MenuConsole(ControleurStation station) {
        this.station = station;
    }

    public void lancer() {
        while (true) {
            System.out.println("\nSnowRide | " + station.nomDuDomaine());
            System.out.println("1. Afficher les points du domaine");
            System.out.println("2. Consulter les pistes et les remontées ouvertes");
            System.out.println("3. Rechercher le trajet le plus rapide");
            System.out.println("4. Choisir un domaine skiable");
            System.out.println("5. Charger un jeu de test");
            System.out.println("0. Quitter");
            System.out.print("Votre choix : ");
            if (!clavier.hasNextLine()) return;
            switch (clavier.nextLine().trim()) {
                case "1" -> afficherPoints();
                case "2" -> station.installationsOuvertes().forEach(i ->
                        System.out.printf("%s | %s | %s%n", i.getId(), i.getNom(), i.getDescriptionType()));
                case "3" -> rechercher();
                case "4" -> choisirDomaine(false);
                case "5" -> choisirDomaine(true);
                case "0" -> { return; }
                default -> System.out.println("Choisissez un numéro entre 0 et 5.");
            }
        }
    }

    private void afficherPoints() {
        station.points().forEach(p ->
                System.out.printf("%s | %s | %d m%n", p.getId(), p.getNom(), p.getAltitude()));
    }

    private void choisirDomaine(boolean jeuDeTest) {
        try {
            var domaines = station.domainesDisponibles(jeuDeTest);
            if (domaines.isEmpty()) {
                System.out.println(jeuDeTest ? "Aucun jeu de test trouvé." : "Aucun domaine skiable trouvé.");
                return;
            }
            for (int i = 0; i < domaines.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, domaines.get(i));
            }
            System.out.println("0. Revenir au menu");
            System.out.print(jeuDeTest ? "Jeu de test à charger : " : "Domaine à charger : ");
            if (!clavier.hasNextLine()) return;
            int choix = Integer.parseInt(clavier.nextLine().trim());
            if (choix == 0) return;
            if (choix < 1 || choix > domaines.size()) {
                System.out.println("Choisis un numéro de la liste.");
                return;
            }
            int nbGroupes = station.chargerDomaine(domaines.get(choix - 1), jeuDeTest);
            System.out.println("Domaine chargé : " + station.nomDuDomaine());
            if (nbGroupes > 0) {
                System.out.println("Groupes de skieurs chargés : " + nbGroupes);
            }
            for (var point : station.pointsIsoles()) {
                System.out.printf("Attention : le point %s (%s) n'est relié à aucune liaison.%n",
                        point.getNom(), point.getId());
            }
        } catch (NumberFormatException e) {
            System.out.println("Choisis un numéro de la liste.");
        } catch (DonneesInvalidesException e) {
            System.out.println("Chargement refusé : " + e.getMessage());
        }
    }

    private void rechercher() {
        afficherPoints();
        System.out.print("Identifiant du départ : ");
        if (!clavier.hasNextLine()) return;
        String depart = clavier.nextLine().trim();
        System.out.print("Identifiant de l’arrivée : ");
        if (!clavier.hasNextLine()) return;
        String arrivee = clavier.nextLine().trim();
        try {
            System.out.println(station.trajetRapide(depart, arrivee));
        } catch (ElementIntrouvableException | AucunItineraireException e) {
            System.out.println(e.getMessage());
        }
    }
}
