package snowride;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import snowride.controleur.ControleurStation;
import snowride.donnees.DomaineExemple;
import snowride.exceptions.DonneesInvalidesException;
import snowride.vue.graphique.InterfaceSnowRide;

/**
 * Point d'entrée de l'interface graphique (Swing).
 * Elle utilise le même contrôleur que la console, seule la vue change.
 */
public final class MainGraphique {
    private MainGraphique() {
    }

    /** Ouvre la fenêtre SnowRide avec le domaine d'exemple. */
    public static void main(String[] args) {
        // Swing demande de créer la fenêtre dans son propre fil d'exécution
        SwingUtilities.invokeLater(() -> {
            try {
                var station = new ControleurStation(DomaineExemple.creer());
                JFrame fenetre = new JFrame("SnowRide");
                fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                fenetre.setContentPane(new InterfaceSnowRide(station));
                fenetre.pack();
                var espace = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                fenetre.setMinimumSize(new Dimension(Math.min(920, espace.width), Math.min(620, espace.height)));
                fenetre.setSize(Math.min(fenetre.getWidth(), espace.width), Math.min(fenetre.getHeight(), espace.height));
                fenetre.setLocationRelativeTo(null);
                fenetre.setVisible(true);
            } catch (DonneesInvalidesException e) {
                javax.swing.JOptionPane.showMessageDialog(null, e.getMessage(), "SnowRide",
                        javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}