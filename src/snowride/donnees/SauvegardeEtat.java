package snowride.donnees;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import snowride.modele.DomaineSkiable;

/** Enregistre les états d'ouverture du domaine dans son fichier etat.csv. */
public final class SauvegardeEtat {
    private SauvegardeEtat() {
    }

    /**
     * Écrit le fichier d'état dans le dossier du domaine chargé.
     *
     * @param domaine domaine dont on enregistre les états
     * @param dossier dossier des fichiers CSV du domaine
     * @return chemin du fichier d'état écrit
     * @throws IOException si l'écriture ou le remplacement du fichier échoue
     */
    public static Path enregistrer(DomaineSkiable domaine, Path dossier) throws IOException {
        List<String> lignes = new ArrayList<>();
        lignes.add("identifiant;etat");
        for (var installation : domaine.getInstallations()) {
            lignes.add(installation.getId() + ";" + (installation.estOuverte() ? "OUVERT" : "FERME"));
        }
        for (var equipement : domaine.getEquipements()) {
            lignes.add(equipement.getId() + ";" + (equipement.estDisponible() ? "OUVERT" : "FERME"));
        }

        Path destination = dossier.resolve("etat.csv");
        Path temporaire = Files.createTempFile(dossier, "etat-", ".tmp");
        try {
            Files.write(temporaire, lignes, StandardCharsets.UTF_8);
            try {
                Files.move(temporaire, destination, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaire, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaire);
        }
        return destination;
    }
}
