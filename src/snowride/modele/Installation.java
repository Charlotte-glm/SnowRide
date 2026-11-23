package snowride.modele;

public interface Installation {
    String getId();

    String getNom();

    /** @return ex. "Piste rouge", "Télésiège" */
    String getDescriptionType();

    boolean estOuverte();

    void ouvrir();

    void fermer();
}
