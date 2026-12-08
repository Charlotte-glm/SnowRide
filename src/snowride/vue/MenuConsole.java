package snowride.vue;

import java.io.IOException;
import java.util.Collection;
import java.util.Locale;
import java.util.Scanner;
import snowride.controleur.ControleurStation;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.Installation;
import snowride.modele.Niveau;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.TypeRemontee;
import snowride.modele.algo.AnalyseCapacite;
import snowride.modele.algo.Critere;
import snowride.modele.algo.CriteresRecherche;
import snowride.modele.algo.FlotMaximal;

/**
 * La vue console du projet (le V de MVC).
 * Elle affiche les menus, lit ce que l'usager tape au clavier et demande
 * les calculs au contrôleur. Elle ne fait aucun calcul elle-même.
 * Il y a deux profils : usager (menu principal) et gestionnaire.
 */
public class MenuConsole {
    private final ControleurStation station;
    private final Scanner clavier = new Scanner(System.in);

    /** Crée le menu, relié au contrôleur qui fera les calculs. */
    public MenuConsole(ControleurStation station) {
        this.station = station;
    }

    /** Affiche le menu usager en boucle jusqu'à ce qu'on tape 0. */
    public void lancer() {
        while (true) {
            System.out.println("\nSnowRide - profil usager | " + station.nomDuDomaine());
            System.out.println("1. Afficher les points du domaine");
            System.out.println("2. Consulter les pistes et les remontées ouvertes");
            System.out.println("3. Rechercher le trajet le plus rapide");
            System.out.println("4. Choisir un domaine skiable");
            System.out.println("5. Charger un jeu de test");
            System.out.println("6. Passer en profil gestionnaire");
            System.out.println("7. Rechercher un itinéraire avec des critères");
            System.out.println("8. Rechercher un parcours de glisse");
            System.out.println("0. Quitter");
            System.out.print("Votre choix : ");
            if (!clavier.hasNextLine()) return;
            switch (clavier.nextLine().trim()) {
                case "1" -> afficherPoints();
                case "2" -> afficherInstallations("Installations ouvertes", station.installationsOuvertes());
                case "3" -> rechercher();
                case "4" -> choisirDomaine(false);
                case "5" -> choisirDomaine(true);
                case "6" -> menuGestionnaire();
                case "7" -> rechercherAvecCriteres();
                case "8" -> rechercherGlisse();
                case "0" -> { return; }
                default -> System.out.println("Choisissez un numéro entre 0 et 8.");
            }
        }
    }

    /** Affiche tous les points du domaine (identifiant, nom, altitude). */
    private void afficherPoints() {
        afficherPoints(station.points());
    }

    /** Affiche une liste de points, une ligne par point. */
    private void afficherPoints(Collection<Point> points) {
        points.forEach(p ->
                System.out.printf("%s | %s | %d m%n", p.getId(), p.getNom(), p.getAltitude()));
    }

    /** Menu du profil gestionnaire : ouvrir, fermer, simuler, sauvegarder, capacités. */
    private void menuGestionnaire() {
        while (true) {
            System.out.println("\nSnowRide - profil gestionnaire | " + station.nomDuDomaine());
            System.out.println("1. Consulter l’état du domaine");
            System.out.println("2. Fermer une piste, une remontée ou un équipement");
            System.out.println("3. Rouvrir une piste, une remontée ou un équipement");
            System.out.println("4. Afficher les points accessibles");
            System.out.println("5. Simuler une fermeture");
            System.out.println("6. Sauvegarder l’état");
            System.out.println("7. Capacités et saturation des remontées");
            System.out.println("0. Revenir au menu principal");
            String choix = demander("Votre choix : ");
            if (choix == null || choix.equals("0")) return;
            try {
                switch (choix) {
                    case "1" -> afficherEtat();
                    case "2" -> changerEtat(false);
                    case "3" -> changerEtat(true);
                    case "4" -> afficherPointsAccessibles();
                    case "5" -> simulerFermeture();
                    case "6" -> System.out.println("État sauvegardé dans " + station.sauvegarderEtat());
                    case "7" -> menuCapacite();
                    default -> System.out.println("Choisissez un numéro entre 0 et 7.");
                }
            } catch (ElementIntrouvableException e) {
                System.out.println(e.getMessage());
            } catch (IOException e) {
                System.out.println("Sauvegarde impossible : " + e.getMessage());
            }
        }
    }

    /** Affiche les installations ouvertes, fermées et l'état des équipements. */
    private void afficherEtat() {
        afficherInstallations("Installations ouvertes", station.installationsOuvertes());
        afficherInstallations("Installations fermées", station.installationsFermees());
        System.out.println("Équipements :");
        if (station.equipements().isEmpty()) {
            System.out.println("  Aucun équipement.");
        }
        station.equipements().forEach(e -> System.out.printf("  %s | %s | %s | %s%n",
                e.getId(), e.getNom(), e.getPoint().getNom(),
                e.estDisponible() ? "ouvert" : "fermé"));
    }

    /** Sous-menu des capacités : flot maximal, charge des remontées et simulations. */
    private void menuCapacite() {
        while (true) {
            System.out.println("\nCapacités | " + station.nomDuDomaine());
            System.out.println("1. Calculer le flot maximal et repérer les goulots");
            System.out.println("2. Analyser la charge des remontées");
            System.out.println("3. Simuler une nouvelle capacité");
            System.out.println("4. Simuler une remontée parallèle");
            System.out.println("0. Revenir au menu gestionnaire");
            String choix = demander("Votre choix : ");
            if (choix == null || choix.equals("0")) return;
            try {
                switch (choix) {
                    case "1" -> demanderFlot();
                    case "2" -> afficherCharges(station.bilanCapacite());
                    case "3" -> simulerCapacite(false);
                    case "4" -> simulerCapacite(true);
                    default -> System.out.println("Choisissez un numéro entre 0 et 4.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Saisis une capacité entière, en skieurs par heure.");
            } catch (ElementIntrouvableException | DonneesInvalidesException | IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /** Demande le départ et l'arrivée puis affiche le flot maximal entre les deux. */
    private void demanderFlot() throws ElementIntrouvableException {
        afficherPoints();
        String depart = demander("Identifiant du départ : ");
        if (depart == null) return;
        String arrivee = demander("Identifiant de l’arrivée : ");
        if (arrivee == null) return;
        afficherFlot(station.flotMaximal(depart, arrivee));
    }

    /** Affiche le débit maximal et les remontées qui forment le goulot (coupe minimale). */
    private void afficherFlot(FlotMaximal flot) {
        if (flot.estIllimite()) {
            System.out.println("Flot maximal illimité dans le modèle : un trajet existe uniquement par les pistes.");
            return;
        }
        System.out.printf("Flot maximal : %d skieurs/h%n", flot.getValeur());
        if (flot.getValeur() == 0) {
            System.out.println("Aucun trajet ouvert entre ces deux points.");
            return;
        }
        System.out.println("Goulots d’étranglement dans la coupe minimale :");
        for (Remontee remontee : flot.getCoupeMinimale()) {
            System.out.printf("  %s | %s | %.0f %% du débit de la remontée utilisé%n",
                    remontee.getId(), remontee.getNom(), 100.0 * flot.getTauxSaturation(remontee));
        }
    }

    /** Affiche la charge de chaque remontée en % de sa capacité (saturée au-delà de 100 %). */
    private void afficherCharges(AnalyseCapacite.Bilan bilan) {
        if (bilan.charges().isEmpty()) {
            System.out.println("Aucun flux à analyser. Charge un domaine avec un fichier flux.csv renseigné.");
            return;
        }
        System.out.println("Charge estimée à partir des itinéraires les plus rapides :");
        for (var charge : bilan.charges()) {
            double taux = charge.pourcentage();
            String etat = !charge.ouverte() ? "fermée"
                    : taux >= 100 ? "saturée"
                    : taux >= 80 ? "à surveiller"
                    : "disponible";
            System.out.printf("  %s | %s | %d / %d skieurs/h | %.0f %% | %s%n",
                    charge.id(), charge.nom(), charge.skieurs(), charge.capacite(), taux, etat);
        }
        for (var groupe : bilan.groupesSansItineraire()) {
            System.out.printf("  Aucun itinéraire ouvert de %s à %s pour %d skieurs/h.%n",
                    groupe.depart().getNom(), groupe.arrivee().getNom(), groupe.nombre());
        }
    }

    /**
     * Simule une nouvelle capacité pour une remontée, ou l'ajout d'une ligne parallèle,
     * et affiche les résultats avant et après pour comparer.
     */
    private void simulerCapacite(boolean parallele)
            throws ElementIntrouvableException, DonneesInvalidesException {
        afficherPoints();
        String depart = demander("Identifiant du départ : ");
        if (depart == null) return;
        String arrivee = demander("Identifiant de l’arrivée : ");
        if (arrivee == null) return;
        String id = demander("Identifiant de la remontée (ex. R2) : ");
        if (id == null) return;
        String valeur = demander(parallele ? "Capacité de la ligne parallèle (skieurs/h) : "
                : "Nouvelle capacité de la remontée (skieurs/h) : ");
        if (valeur == null) return;
        var simulation = station.simulerCapacite(depart, arrivee, id, Integer.parseInt(valeur), parallele);
        System.out.println("État actuel");
        afficherFlot(simulation.flotAvant());
        afficherCharges(simulation.chargeAvant());
        System.out.println("Scénario simulé");
        afficherFlot(simulation.flotApres());
        afficherCharges(simulation.chargeApres());
    }

    /** Affiche une liste de pistes et remontées avec un titre (capacité en plus pour les remontées). */
    private void afficherInstallations(String titre, Collection<Installation> installations) {
        System.out.printf("%s (%d) :%n", titre, installations.size());
        if (installations.isEmpty()) {
            System.out.println("  Aucune installation.");
        }
        for (Installation installation : installations) {
            System.out.printf("  %s | %s | %s", installation.getId(), installation.getNom(),
                    installation.getDescriptionType());
            if (installation instanceof Remontee remontee) {
                System.out.printf(" | %d skieurs/h", remontee.getCapacite());
            }
            System.out.println();
        }
    }

    /** Demande un identifiant puis ouvre ou ferme l'élément correspondant. */
    private void changerEtat(boolean ouvrir) throws ElementIntrouvableException {
        String id = demander("Identifiant de l’élément (ex. P4, R1 ou E3) : ");
        if (id == null) return;
        String nom = station.modifierEtat(id, ouvrir);
        System.out.println(nom + (ouvrir ? " : état ouvert." : " : état fermé."));
    }

    /** Affiche tous les points qu'on peut atteindre depuis un départ choisi. */
    private void afficherPointsAccessibles() throws ElementIntrouvableException {
        afficherPoints();
        String depart = demander("Identifiant du départ : ");
        if (depart == null) return;
        var accessibles = station.pointsAccessibles(depart);
        System.out.printf("Points accessibles (%d) :%n", accessibles.size());
        afficherPoints(accessibles);
    }

    /** Montre les points qui deviendraient inaccessibles si on fermait une installation. */
    private void simulerFermeture() throws ElementIntrouvableException {
        afficherPoints();
        String depart = demander("Identifiant du départ : ");
        if (depart == null) return;
        String id = demander("Identifiant de la piste ou remontée à simuler : ");
        if (id == null) return;
        var perdus = station.simulerFermeture(depart, id);
        if (perdus.isEmpty()) {
            System.out.println("Aucun point ne devient inaccessible.");
        } else {
            System.out.printf("Points qui deviendraient inaccessibles (%d) :%n", perdus.size());
            afficherPoints(perdus);
        }
    }

    /** Affiche une question et renvoie la réponse tapée, ou null si l'entrée est terminée. */
    private String demander(String message) {
        System.out.print(message);
        return clavier.hasNextLine() ? clavier.nextLine().trim() : null;
    }

    /**
     * Affiche la liste des domaines (ou des jeux de test) et charge celui choisi.
     * Si le chargement échoue, on garde le domaine d'avant et on affiche l'erreur.
     */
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

    /** Redemande un identifiant de point tant qu'il n'existe pas dans le domaine. */
    private String demanderPointValide(String message) {
        while (true) {
            String id = demander(message);
            if (id == null) return null;

            boolean existe = station.points().stream()
                    .anyMatch(point -> point.getId().equalsIgnoreCase(id));

            if (existe) {
                return id;
            }

            System.out.println("Point inconnu : " + id + ". Saisis un identifiant existant.");
        }
    }

    /** Recherche le trajet le plus rapide entre deux points et l'affiche. */
    private void rechercher() {
        afficherPoints();

        String depart = demanderPointValide("Identifiant du départ : ");
        if (depart == null) return;

        String arrivee = demanderPointValide("Identifiant de l’arrivée : ");
        if (arrivee == null) return;

        try {
            System.out.println(station.trajetRapide(depart, arrivee));
        } catch (ElementIntrouvableException | AucunItineraireException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Recherche un itinéraire avec un critère au choix et des filtres (niveau, types, à éviter). */
    private void rechercherAvecCriteres() {
        afficherPoints();
        String depart = demander("Identifiant du départ : ");
        if (depart == null) return;
        String arrivee = demander("Identifiant de l’arrivée : ");
        if (arrivee == null) return;
        String choix = demander("Critère (1 = durée, 2 = distance, 3 = moins de remontées) [1] : ");
        if (choix == null) return;

        try {
            Critere objectif = switch (choix) {
                case "", "1" -> Critere.DUREE;
                case "2" -> Critere.LONGUEUR;
                case "3" -> Critere.NB_REMONTEES;
                default -> throw new IllegalArgumentException("Choisis un critère entre 1 et 3.");
            };
            CriteresRecherche criteres = new CriteresRecherche(objectif);
            if (lireFiltres(criteres)) {
                System.out.println(station.rechercherItineraire(depart, arrivee, criteres));
            }
        } catch (IllegalArgumentException | ElementIntrouvableException | AucunItineraireException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Demande les réglages du parcours de glisse (descentes, durée max...) puis lance la recherche. */
    private void rechercherGlisse() {
        afficherPoints();
        String depart = demander("Identifiant du départ : ");
        if (depart == null) return;
        String nombre = demander("Nombre de descentes : ");
        if (nombre == null) return;
        String retour = demander("Retour au départ ? (o/n) [n] : ");
        if (retour == null) return;
        String duree = demander("Durée maximale en minutes [Entrée = aucune limite] : ");
        if (duree == null) return;
        String longueur = demander("Longueur minimale par descente en mètres [Entrée = aucune] : ");
        if (longueur == null) return;

        try {
            CriteresRecherche criteres = new CriteresRecherche(Critere.DUREE);
            criteres.setNbDescentes(Integer.parseInt(nombre));
            criteres.setRetourAuDepart(switch (retour.toLowerCase(Locale.ROOT)) {
                case "o", "oui" -> true;
                case "", "n", "non" -> false;
                default -> throw new IllegalArgumentException("Réponds par o ou n pour le retour au départ.");
            });
            if (!duree.isEmpty()) {
                double limite = Double.parseDouble(duree.replace(',', '.'));
                if (!Double.isFinite(limite)) {
                    throw new IllegalArgumentException("Saisis une durée maximale en minutes.");
                }
                criteres.setDureeMax(limite);
            }
            if (!longueur.isEmpty()) {
                criteres.setLongueurMinDescente(Integer.parseInt(longueur));
            }
            if (lireFiltres(criteres)) {
                var parcours = station.rechercherParcours(depart, criteres);
                System.out.println("Parcours de glisse : " + criteres.getNbDescentes() + " descente(s).");
                System.out.println(parcours);
            }
        } catch (NumberFormatException e) {
            System.out.println("Saisis un nombre valide pour les descentes, la durée ou la longueur.");
        } catch (IllegalArgumentException | ElementIntrouvableException | AucunItineraireException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Demande les filtres communs (niveau max, types exclus, éléments à éviter)
     * et les range dans les critères. Renvoie false si l'usager a arrêté la saisie.
     */
    private boolean lireFiltres(CriteresRecherche criteres) throws ElementIntrouvableException {
        String niveau = demander("Niveau maximum (VERTE, BLEUE, ROUGE, NOIRE) [NOIRE] : ");
        if (niveau == null) return false;
        if (!niveau.isEmpty()) {
            criteres.setNiveauMax(Niveau.depuisTexte(niveau));
        }

        String types = demander("Remontées à exclure (TELESKI, TELESIEGE, TELECABINE, TELEPHERIQUE, TAPIS)"
                + " [Entrée = aucun type] : ");
        if (types == null) return false;
        if (!types.isEmpty()) {
            for (String type : types.split("[,;\\s]+")) {
                criteres.exclureType(TypeRemontee.depuisTexte(type));
            }
        }

        String ids = demander("Pistes ou remontées à éviter (ex. P4, R1) [Entrée = aucune] : ");
        if (ids == null) return false;
        if (!ids.isEmpty()) {
            for (String id : ids.split("[,;\\s]+")) {
                station.ajouterInstallationAEviter(criteres, id);
            }
        }
        return true;
    }
}