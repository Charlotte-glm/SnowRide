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

/** Opérations disponibles depuis le menu de la station. */
public class ControleurStation {
    private static final Path DOSSIER_DOMAINES = Path.of("domaines");
    private static final Path DOSSIER_ESSAIS = Path.of("essais");
    private DomaineSkiable domaine;
    private Path dossierActif;

    public ControleurStation(DomaineSkiable domaine) {
        this.domaine = domaine;
    }

    public String nomDuDomaine() {
        return domaine.getNom();
    }

    public Collection<Point> points() {
        return domaine.getPoints();
    }

    public Collection<Installation> installationsOuvertes() {
        return domaine.getInstallationsParEtat(true);
    }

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
     *
     * @param nom nom choisi dans la liste des domaines
     * @param jeuDeTest indique si le dossier se trouve parmi les essais
     * @return nombre de groupes de skieurs chargés avec le domaine
     * @throws DonneesInvalidesException si le domaine est inconnu ou invalide
     */
    public int chargerDomaine(String nom, boolean jeuDeTest) throws DonneesInvalidesException {
        if (!domainesDisponibles(jeuDeTest).contains(nom)) {
            throw new DonneesInvalidesException("Domaine inconnu : " + nom);
        }
        Path racine = jeuDeTest ? DOSSIER_ESSAIS : DOSSIER_DOMAINES;
        Path dossier = racine.resolve(nom);
        var chargement = ChargementDomaine.charger(dossier);
        domaine = chargement.domaine();
        dossierActif = dossier;
        return chargement.groupes().size();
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

    private Point trouverPoint(String id) throws ElementIntrouvableException {
        try {
            return domaine.getPoint(id);
        } catch (ElementIntrouvableException e) {
            return domaine.getPoint(id == null ? null : id.toUpperCase(Locale.ROOT));
        }
    }
}
