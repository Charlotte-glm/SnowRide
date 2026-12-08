package snowride.controleur;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import snowride.donnees.ChargementDomaine;
import snowride.donnees.SauvegardeEtat;
import snowride.exceptions.AucunItineraireException;
import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.*;
import snowride.modele.algo.*;
import snowride.modele.algo.AnalyseCapacite.GroupeSkieurs;

/**
 * Le contrôleur du modèle MVC : il fait le lien entre les vues
 * (menu console et interface graphique) et le modèle.
 * Les vues lui donnent des identifiants en texte (ex. "V", "R1"), lui retrouve
 * les objets du domaine et appelle le bon algorithme.
 * Les deux vues utilisent ce même contrôleur, sans rien dupliquer.
 */
public class ControleurStation {
    private static final Path DOSSIER_DOMAINES = Path.of("domaines");
    private static final Path DOSSIER_ESSAIS = Path.of("essais");
    private DomaineSkiable domaine;
    private Path dossierActif;
    private List<GroupeSkieurs> groupes = List.of();

    /** Crée le contrôleur sur un domaine déjà construit (par exemple le domaine d'exemple). */
    public ControleurStation(DomaineSkiable domaine) {
        this.domaine = domaine;
    }

    public String nomDuDomaine() {
        return domaine.getNom();
    }

    public Collection<Point> points() {
        return domaine.getPoints();
    }

    /** Pistes et remontées actuellement ouvertes. */
    public Collection<Installation> installationsOuvertes() {
        return domaine.getInstallationsParEtat(true);
    }

    /** Pistes et remontées actuellement fermées. */
    public Collection<Installation> installationsFermees() {
        return domaine.getInstallationsParEtat(false);
    }

    public Collection<Equipement> equipements() {
        return domaine.getEquipements();
    }

    /** Modifie l'état d'une piste, d'une remontée ou d'un équipement. */
    public String modifierEtat(String id, boolean ouvrir) throws ElementIntrouvableException {
        for (Equipement equipement : domaine.getEquipements()) {
            if (equipement.getId().equals(id)) {
                equipement.setDisponible(ouvrir);
                return equipement.getNom();
            }
        }
        Installation installation;
        try {
            installation = domaine.getInstallation(id);
        } catch (ElementIntrouvableException e) {
            throw new ElementIntrouvableException("Piste, remontée ou équipement inconnu : " + id);
        }
        if (ouvrir) {
            installation.ouvrir();
        } else {
            installation.fermer();
        }
        return installation.getNom();
    }

    /** Calcule les points accessibles avec l'état courant du domaine. */
    public Set<Point> pointsAccessibles(String depart) throws ElementIntrouvableException {
        return Accessibilite.pointsAccessibles(domaine, trouverPoint(depart));
    }

    /** Calcule les points perdus si la piste ou la remontée indiquée était fermée. */
    public Set<Point> simulerFermeture(String depart, String id) throws ElementIntrouvableException {
        return Accessibilite.pointsPerdus(domaine, trouverPoint(depart), domaine.getInstallation(id));
    }

    /** Calcule le débit horaire maximal et les remontées de la coupe minimale. */
    public FlotMaximal flotMaximal(String depart, String arrivee) throws ElementIntrouvableException {
        return new FlotMaximal(domaine, trouverPoint(depart), trouverPoint(arrivee));
    }

    /** Analyse les demandes du fichier flux.csv sur le réseau actuellement ouvert. */
    public AnalyseCapacite.Bilan bilanCapacite() {
        return bilanCapacite(domaine);
    }

    /** Même calcul de charge, mais sur un domaine donné (utile pour comparer avant/après). */
    private AnalyseCapacite.Bilan bilanCapacite(DomaineSkiable reseau) {
        if (groupes.isEmpty()) {
            return new AnalyseCapacite.Bilan(List.of(), List.of());
        }
        return AnalyseCapacite.calculerCharges(reseau, groupes);
    }

    /** Résultats avant et après un changement de capacité simulé. */
    public record SimulationCapacite(FlotMaximal flotAvant, FlotMaximal flotApres,
                                     AnalyseCapacite.Bilan chargeAvant, AnalyseCapacite.Bilan chargeApres) {
    }

    /** Compare un trajet et la charge horaire avant et après une modification hypothétique. */
    public SimulationCapacite simulerCapacite(String depart, String arrivee, String id, int capacite,
                                              boolean parallele)
            throws ElementIntrouvableException, DonneesInvalidesException {
        Point source = trouverPoint(depart);
        Point destination = trouverPoint(arrivee);
        if (!(domaine.getInstallation(id) instanceof Remontee remontee)) {
            throw new IllegalArgumentException("Choisis l’identifiant d’une remontée.");
        }
        DomaineSkiable scenario = AnalyseCapacite.simuler(domaine, remontee, capacite, parallele);
        return new SimulationCapacite(new FlotMaximal(domaine, source, destination),
                new FlotMaximal(scenario, source, destination), bilanCapacite(domaine), bilanCapacite(scenario));
    }

    /** Sauvegarde les états du dernier domaine chargé depuis des CSV. */
    public Path sauvegarderEtat() throws IOException {
        if (dossierActif == null) {
            throw new IOException("Charge d’abord un domaine CSV avec l’option 4 ou 5 du menu principal.");
        }
        return SauvegardeEtat.enregistrer(domaine, dossierActif);
    }

    /** Renvoie les points sans piste ni remontée, quel que soit l'état des liaisons. */
    public List<Point> pointsIsoles() {
        var pointsRelies = new HashSet<Point>();
        for (Liaison liaison : domaine.getLiaisons()) {
            pointsRelies.add(liaison.getDepart());
            pointsRelies.add(liaison.getArrivee());
        }
        return domaine.getPoints().stream().filter(point -> !pointsRelies.contains(point)).toList();
    }

    /** Renvoie les noms des sous-dossiers proposés dans le menu. */
    public List<String> domainesDisponibles(boolean jeuDeTest) throws DonneesInvalidesException {
        Path racine = jeuDeTest ? DOSSIER_ESSAIS : DOSSIER_DOMAINES;
        try (var dossiers = Files.list(racine)) {
            return dossiers.filter(Files::isDirectory)
                    .map(dossier -> dossier.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException | UncheckedIOException e) {
            throw new DonneesInvalidesException(
                    "Impossible de lire le dossier " + racine.toAbsolutePath().normalize(), e);
        }
    }

    /**
     * Charge un domaine CSV. Le domaine actuel reste actif si le chargement échoue.
     */
    public int chargerDomaine(String nom, boolean jeuDeTest) throws DonneesInvalidesException {
        if (!domainesDisponibles(jeuDeTest).contains(nom)) {
            throw new DonneesInvalidesException("Domaine inconnu : " + nom);
        }
        Path racine = jeuDeTest ? DOSSIER_ESSAIS : DOSSIER_DOMAINES;
        Path dossier = racine.resolve(nom);
        var chargement = ChargementDomaine.charger(dossier);
        domaine = chargement.domaine();
        groupes = chargement.groupes();
        dossierActif = dossier;
        return groupes.size();
    }

    /** Recherche le trajet le plus rapide entre deux identifiants de point. */
    public Itineraire trajetRapide(String depart, String arrivee)
            throws ElementIntrouvableException, AucunItineraireException {
        return rechercherItineraire(depart, arrivee, new CriteresRecherche(Critere.DUREE));
    }

    /** Applique les filtres choisis et calcule l’itinéraire selon le critère demandé. */
    public Itineraire rechercherItineraire(String depart, String arrivee, CriteresRecherche criteres)
            throws ElementIntrouvableException, AucunItineraireException {
        return Dijkstra.rechercher(domaine, trouverPoint(depart), trouverPoint(arrivee), criteres);
    }

    /** Recherche multicritère : somme pondérée de la durée, de la distance et des remontées. */
    public Itineraire rechercherPondere(String depart, String arrivee, CriteresRecherche criteres,
                                        int temps, int distance, int remontees)
            throws ElementIntrouvableException, AucunItineraireException {
        return Dijkstra.rechercherPondere(domaine, trouverPoint(depart), trouverPoint(arrivee),
                criteres, temps, distance, remontees);
    }

    /** Recherche une glisse selon le nombre de descentes et les contraintes demandées. */
    public Itineraire rechercherParcours(String depart, CriteresRecherche criteres)
            throws ElementIntrouvableException, AucunItineraireException {
        return ParcoursGlisse.rechercher(domaine, trouverPoint(depart), criteres);
    }

    /** Ajoute l'identifiant d'une piste ou d’une remontée existante aux éléments à éviter. */
    public void ajouterInstallationAEviter(CriteresRecherche criteres, String id)
            throws ElementIntrouvableException {
        Installation installation;
        try {
            installation = domaine.getInstallation(id);
        } catch (ElementIntrouvableException e) {
            installation = domaine.getInstallation(id.toUpperCase(Locale.ROOT));
        }
        criteres.eviter(installation.getId());
    }

    /** Retrouve un point à partir de son identifiant tapé par l'usager. */
    private Point trouverPoint(String id) throws ElementIntrouvableException {
        try {
            return domaine.getPoint(id);
        } catch (ElementIntrouvableException e) {
            return domaine.getPoint(id == null ? null : id.toUpperCase(Locale.ROOT));
        }
    }
}