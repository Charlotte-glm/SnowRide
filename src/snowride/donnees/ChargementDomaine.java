package snowride.donnees;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import snowride.exceptions.DonneesInvalidesException;
import snowride.exceptions.ElementIntrouvableException;
import snowride.modele.CategorieEquipement;
import snowride.modele.DomaineSkiable;
import snowride.modele.Equipement;
import snowride.modele.Installation;
import snowride.modele.Niveau;
import snowride.modele.Piste;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.TronconPiste;
import snowride.modele.TypeRemontee;
import snowride.modele.algo.AnalyseCapacite.GroupeSkieurs;

/**
 * Lit et valide les fichiers CSV d'un domaine skiable.
 * Un domaine est un dossier avec points.csv, pistes.csv, liaisons.csv,
 * equipements.csv, etat.csv et éventuellement flux.csv.
 * Les lignes qui commencent par # sont des commentaires et sont ignorées.
 * À la moindre erreur, on lance une exception avec le fichier et le numéro de ligne.
 */
public final class ChargementDomaine {
    // classe utilitaire : que des méthodes static, on ne crée pas d'objet
    private ChargementDomaine() {
    }

    /** Domaine et groupes chargés à partir d'un même dossier. */
    public record DomaineCharge(DomaineSkiable domaine, List<GroupeSkieurs> groupes) {
        // on copie la liste pour qu'elle ne soit plus modifiable
        public DomaineCharge {
            groupes = List.copyOf(groupes);
        }
    }

    /**
     * Construit un domaine à partir d'un dossier de fichiers CSV.
     */
    public static DomaineCharge charger(Path dossier) throws DonneesInvalidesException {
        Path chemin = dossier.toAbsolutePath().normalize();
        DomaineSkiable domaine = new DomaineSkiable(chemin.getFileName().toString());
        lire(chemin, "points.csv", "identifiant;nom;altitude", (c, ligne) ->
                domaine.ajouterPoint(new Point(c[0], c[1], entier(c[2], "Altitude"))));
        if (domaine.getNbPoints() == 0) {
            throw new DonneesInvalidesException("points.csv : le domaine doit contenir au moins un point.");
        }

        // les pistes sont lues avant les liaisons, car un tronçon a besoin de sa piste
        Map<String, Piste> pistes = new LinkedHashMap<>();
        Map<String, Integer> lignesPistes = new LinkedHashMap<>();
        lire(chemin, "pistes.csv", "identifiant;nom;niveau", (c, ligne) -> {
            Piste piste = new Piste(c[0], c[1], Niveau.depuisTexte(c[2]));
            domaine.ajouterPiste(piste);
            pistes.put(piste.getId(), piste);
            lignesPistes.put(piste.getId(), ligne);
        });

        // les tronçons sont gardés de côté, triés par ordre, et ajoutés au domaine seulement après
        Map<Piste, TreeMap<Integer, TronconLu>> troncons = new LinkedHashMap<>();
        Set<String> idsLiaisons = new HashSet<>();
        lire(chemin, "liaisons.csv",
                "identifiant;nature;depart;arrivee;longueur;duree;piste;ordre;nom;type;capaciteHoraire",
                (c, ligne) -> {
                    if (!idsLiaisons.add(c[0])) {
                        throw new IllegalArgumentException("Identifiant de liaison en double : " + c[0]);
                    }
                    Point depart = domaine.getPoint(c[2]);
                    Point arrivee = domaine.getPoint(c[3]);
                    int longueur = positif(c[4], "Longueur");
                    int duree = positif(c[5], "Durée");
                    switch (c[1]) {
                        case "REMONTEE" -> {
                            if (!c[6].isEmpty() || !c[7].isEmpty()) {
                                throw new IllegalArgumentException("Les champs piste et ordre doivent rester vides.");
                            }
                            int capacite = positif(c[10], "Capacité de " + c[0]);
                            domaine.ajouterLiaison(new Remontee(c[0], c[8], depart, arrivee,
                                    TypeRemontee.depuisTexte(c[9]), longueur, duree, capacite));
                        }
                        case "TRONCON" -> {
                            if (!c[8].isEmpty() || !c[9].isEmpty() || !c[10].isEmpty()) {
                                throw new IllegalArgumentException(
                                        "Les champs nom, type et capacité doivent rester vides pour un tronçon.");
                            }
                            Piste piste = pistes.get(c[6]);
                            if (piste == null) {
                                throw new IllegalArgumentException("Piste inconnue : " + c[6]);
                            }
                            int ordre = positif(c[7], "Ordre du tronçon");
                            TronconPiste troncon = new TronconPiste(c[0], piste, depart, arrivee, longueur, duree);
                            var parOrdre = troncons.computeIfAbsent(piste, cle -> new TreeMap<>());
                            if (parOrdre.putIfAbsent(ordre, new TronconLu(troncon, ligne)) != null) {
                                throw new IllegalArgumentException("Ordre " + ordre + " en double pour " + piste.getId());
                            }
                        }
                        default -> throw new IllegalArgumentException("Nature de liaison inconnue : " + c[1]);
                    }
                });

        // chaque piste doit avoir des tronçons numérotés 1, 2, 3... qui se suivent sans trou
        for (Piste piste : pistes.values()) {
            var parOrdre = troncons.get(piste);
            if (parOrdre == null) {
                throw new DonneesInvalidesException("pistes.csv ligne " + lignesPistes.get(piste.getId())
                        + " : la piste " + piste.getId() + " est sans tronçon.");
            }
            int ordreAttendu = 1;
            Point finPrecedente = null;
            for (var entree : parOrdre.entrySet()) {
                TronconLu lu = entree.getValue();
                TronconPiste troncon = lu.troncon();
                if (entree.getKey() != ordreAttendu++
                        || (finPrecedente != null && !finPrecedente.equals(troncon.getDepart()))) {
                    throw new DonneesInvalidesException("liaisons.csv ligne " + lu.ligne()
                            + " : les tronçons de " + piste.getId() + " ne s'enchaînent pas.");
                }
                domaine.ajouterLiaison(troncon);
                finPrecedente = troncon.getArrivee();
            }
        }

        Map<String, Installation> installations = new LinkedHashMap<>();
        for (Installation installation : domaine.getInstallations()) {
            installations.put(installation.getId(), installation);
        }
        Map<String, Equipement> equipements = new LinkedHashMap<>();
        lire(chemin, "equipements.csv", "identifiant;nom;categorie;point", (c, ligne) -> {
            if (installations.containsKey(c[0])) {
                throw new IllegalArgumentException("Cette installation utilise déjà l'identifiant " + c[0]);
            }
            Equipement equipement = new Equipement(c[0], c[1], CategorieEquipement.depuisTexte(c[2]),
                    domaine.getPoint(c[3]));
            domaine.ajouterEquipement(equipement);
            equipements.put(equipement.getId(), equipement);
        });

        // etat.csv dit si chaque piste, remontée ou équipement est ouvert ou fermé
        Set<String> etatsLus = new HashSet<>();
        lire(chemin, "etat.csv", "identifiant;etat", (c, ligne) -> {
            if (!etatsLus.add(c[0])) {
                throw new IllegalArgumentException("État en double pour " + c[0]);
            }
            boolean ouvert = switch (c[1]) {
                case "OUVERT" -> true;
                case "FERME" -> false;
                default -> throw new IllegalArgumentException("État inconnu : " + c[1]);
            };
            Equipement equipement = equipements.get(c[0]);
            Installation installation = installations.get(c[0]);
            if (equipement != null) {
                equipement.setDisponible(ouvert);
            } else if (installation == null) {
                throw new IllegalArgumentException("Identifiant inconnu : " + c[0]);
            } else if (ouvert) {
                installation.ouvrir();
            } else {
                installation.fermer();
            }
        });
        // flux.csv est facultatif : il sert seulement à l'analyse des capacités
        List<GroupeSkieurs> groupes = new ArrayList<>();
        if (!Files.notExists(chemin.resolve("flux.csv"))) {
            lire(chemin, "flux.csv", "depart;arrivee;nombre", (c, ligne) ->
                    groupes.add(new GroupeSkieurs(domaine.getPoint(c[0]), domaine.getPoint(c[1]),
                            positif(c[2], "Nombre de skieurs"))));
        }
        return new DomaineCharge(domaine, groupes);
    }

    /**
     * Lit un fichier CSV ligne par ligne et donne chaque ligne à "lecture".
     * Saute les lignes vides, les commentaires (#) et la ligne d'en-tête.
     * Vérifie le nombre de colonnes, et transforme toute erreur en
     * DonneesInvalidesException avec le nom du fichier et la ligne.
     */
    private static void lire(Path dossier, String fichier, String entete, Lecture lecture)
            throws DonneesInvalidesException {
        String[] colonnes = entete.split(";");
        Path chemin = dossier.resolve(fichier);
        if (!Files.isRegularFile(chemin)) {
            throw new DonneesInvalidesException("Fichier manquant ou inaccessible : " + fichier);
        }
        try (BufferedReader lecteur = Files.newBufferedReader(chemin, StandardCharsets.UTF_8)) {
            String texte;
            int ligne = 0;
            boolean premiereLigneUtile = true;
            while ((texte = lecteur.readLine()) != null) {
                ligne++;
                // certains éditeurs (Excel...) ajoutent un caractère invisible au début du fichier
                if (ligne == 1 && texte.startsWith("\uFEFF")) {
                    texte = texte.substring(1);
                }
                if (texte.isBlank() || texte.stripLeading().startsWith("#")) {
                    continue;
                }
                String[] champs = texte.split(";", -1);
                Arrays.setAll(champs, i -> champs[i].strip());
                if (premiereLigneUtile && Arrays.equals(champs, colonnes)) {
                    premiereLigneUtile = false;
                    continue;
                }
                premiereLigneUtile = false;
                try {
                    if (champs.length != colonnes.length) {
                        throw new IllegalArgumentException(colonnes.length + " colonnes attendues, "
                                + champs.length + " trouvées.");
                    }
                    lecture.lire(champs, ligne);
                } catch (IllegalArgumentException | DonneesInvalidesException | ElementIntrouvableException e) {
                    throw new DonneesInvalidesException(fichier + " ligne " + ligne + " : "
                            + e.getMessage(), e);
                }
            }
        } catch (IOException e) {
            throw new DonneesInvalidesException("Impossible de lire " + fichier + " : " + e.getMessage(), e);
        }
    }

    /** Convertit le texte en entier, avec un message clair si ce n'est pas un nombre. */
    private static int entier(String texte, String champ) {
        if (texte.isEmpty()) {
            throw new IllegalArgumentException(champ + " obligatoire.");
        }
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(champ + " : entier attendu, valeur lue « " + texte + " ».");
        }
    }

    /** Comme entier, mais la valeur doit en plus être strictement positive. */
    private static int positif(String texte, String champ) {
        int valeur = entier(texte, champ);
        if (valeur <= 0) {
            throw new IllegalArgumentException(champ + " : valeur positive attendue, valeur lue " + valeur + ".");
        }
        return valeur;
    }

    /** Ce qu'on fait avec une ligne lue (on l'écrit avec une lambda pour chaque fichier). */
    @FunctionalInterface
    private interface Lecture {
        void lire(String[] champs, int ligne) throws DonneesInvalidesException, ElementIntrouvableException;
    }

    /** Un tronçon lu avec son numéro de ligne, pour les messages d'erreur. */
    private record TronconLu(TronconPiste troncon, int ligne) {
    }
}