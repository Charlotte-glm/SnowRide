package snowride.modele;

/**
 * Une installation que le gestionnaire peut ouvrir ou fermer
 * (une piste ou une remontée).
 */
public interface Installation {

    /** Identifiant unique, par exemple "P3" ou "R1". */
    String getId();

    /** Nom affiché à l'usager. */
    String getNom();

    /** Type en texte, par exemple "Piste rouge" ou "Télésiège". */
    String getDescriptionType();

    /** Vrai si l'installation est ouverte. */
    boolean estOuverte();

    /** Ouvre l'installation. */
    void ouvrir();

    /** Ferme l'installation : les itinéraires ne passeront plus par elle. */
    void fermer();
}