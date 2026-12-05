package snowride.controleur;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import snowride.donnees.ChargementDomaine;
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
        var chargement = ChargementDomaine.charger(racine.resolve(nom));
        domaine = chargement.domaine();
        return chargement.groupes().size();
    }

    /** Recherche le trajet le plus rapide entre deux identifiants de point. */
    public Itineraire trajetRapide(String depart, String arrivee)
            throws ElementIntrouvableException, AucunItineraireException {
        return Dijkstra.rechercher(domaine, trouverPoint(depart), trouverPoint(arrivee),
                new CriteresRecherche(Critere.DUREE));
    }

    private Point trouverPoint(String id) throws ElementIntrouvableException {
        try {
            return domaine.getPoint(id);
        } catch (ElementIntrouvableException e) {
            return domaine.getPoint(id == null ? null : id.toUpperCase(Locale.ROOT));
        }
    }
}
