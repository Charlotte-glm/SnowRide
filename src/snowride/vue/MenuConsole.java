package snowride.vue;

import java.util.Locale;
import java.util.Scanner;
import snowride.controleur.ControleurStation;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.ElementIntrouvableException;

/** Première vue de SnowRide : consultation et recherche sur le domaine d'exemple. */
public class MenuConsole {
    private final ControleurStation station;
    private final Scanner clavier = new Scanner(System.in);

    public MenuConsole(ControleurStation station) {
        this.station = station;
    }

    public void lancer() {
        System.out.println("SnowRide | " + station.nomDuDomaine());
        while (true) {
            System.out.println("\n1. Afficher les points du domaine");
            System.out.println("2. Consulter les pistes et les remontées ouvertes");
            System.out.println("3. Rechercher le trajet le plus rapide");
            System.out.println("0. Quitter");
            System.out.print("Votre choix : ");
            if (!clavier.hasNextLine()) return;
            switch (clavier.nextLine().trim()) {
                case "1" -> afficherPoints();
                case "2" -> station.installationsOuvertes().forEach(i ->
                        System.out.printf("%s | %s | %s%n", i.getId(), i.getNom(), i.getDescriptionType()));
                case "3" -> rechercher();
                case "0" -> { return; }
                default -> System.out.println("Choisissez un numéro entre 0 et 3.");
            }
        }
    }

    private void afficherPoints() {
        station.points().forEach(p ->
                System.out.printf("%s | %s | %d m%n", p.getId(), p.getNom(), p.getAltitude()));
    }

    private void rechercher() {
        afficherPoints();
        System.out.print("Identifiant du départ : ");
        if (!clavier.hasNextLine()) return;
        String depart = clavier.nextLine().trim().toUpperCase(Locale.ROOT);
        System.out.print("Identifiant de l’arrivée : ");
        if (!clavier.hasNextLine()) return;
        String arrivee = clavier.nextLine().trim().toUpperCase(Locale.ROOT);
        try {
            System.out.println(station.trajetRapide(depart, arrivee));
        } catch (ElementIntrouvableException | AucunItineraireException e) {
            System.out.println(e.getMessage());
        }
    }
}
