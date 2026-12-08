package snowride.vue.graphique;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import snowride.modele.Liaison;
import snowride.modele.algo.Itineraire;

/**
 * La fenêtre qui s'ouvre après un calcul pour montrer le détail du trajet :
 * départ et arrivée, durée, distance, nombre de remontées (ou de descentes),
 * puis la liste des étapes. Elle affiche seulement un Itineraire déjà calculé.
 */
final class FenetreTrajet {
    private static final Color ENCRE = CarteDomaine.ENCRE;
    private static final Color FOND = new Color(0xEFF6FC);
    private static final Color PRUNE = new Color(0x164C77);

    // classe utilitaire : on ne crée pas d'objet
    private FenetreTrajet() {
    }

    /**
     * Ouvre la fenêtre de détail au-dessus de la fenêtre principale.
     * descentes vaut 0 pour un itinéraire normal ; score est le texte du multicritère (ou vide).
     */
    static void ouvrir(Component parent, Itineraire trajet, int descentes, String score) {
        var proprietaire = SwingUtilities.getWindowAncestor(parent);
        // Le panneau est aussi rendu hors écran pour les aperçus et les tests.
        if (proprietaire == null) return;
        var dialogue = new JDialog(proprietaire, "SnowRide · Détail du trajet", Dialog.ModalityType.DOCUMENT_MODAL);
        dialogue.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogue.setContentPane(contenu(trajet, descentes, score, dialogue::dispose));
        dialogue.pack();
        dialogue.setMinimumSize(new Dimension(560, 430));
        dialogue.setLocationRelativeTo(parent);
        dialogue.setVisible(true);
    }

    /** Construit tout le contenu de la fenêtre (en-tête, chiffres, étapes, bouton retour). */
    static JPanel contenu(Itineraire trajet, int descentes, String score, Runnable fermer) {
        JPanel racine = new JPanel(new BorderLayout(0, 14));
        racine.setPreferredSize(new Dimension(720, trajet.getEtapes().size() <= 2 ? 492 : 575));
        racine.setBackground(FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(17, 18, 16, 18));

        JPanel haut = colonne(new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(0xD5EDFF), getWidth(), getHeight(), new Color(0xEEE7F9)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g.dispose();
            }
        });
        haut.setBorder(BorderFactory.createEmptyBorder(14, 17, 14, 17));
        haut.add(label(descentes > 0 ? "Parcours de glisse" : "Votre itinéraire", 15, true, PRUNE));
        haut.add(Box.createVerticalStrut(3));
        haut.add(label(trajet.getDepart().getNom() + "  →  " + trajet.getArrivee().getNom(), 26, true, ENCRE));
        if (!score.isEmpty()) {
            haut.add(Box.createVerticalStrut(5));
            haut.add(label(score, 14, false, PRUNE));
        }
        racine.add(haut, BorderLayout.NORTH);

        JPanel milieu = new JPanel(new BorderLayout(0, 12));
        milieu.setOpaque(false);
        JPanel chiffres = new JPanel(new GridLayout(1, 3, 10, 0));
        chiffres.setOpaque(false);
        chiffres.add(indicateur("Durée", String.format(Locale.FRANCE, "%.0f min", trajet.getDureeTotale()), 0xDBEEFD));
        chiffres.add(indicateur("Distance", String.format(Locale.FRANCE, "%,d m", trajet.getLongueurTotale()), 0xFBE7EA));
        chiffres.add(indicateur(descentes > 0 ? "Descentes" : "Remontées",
                Integer.toString(descentes > 0 ? descentes : trajet.getNbRemontees()), 0xE7E5F8));
        milieu.add(chiffres, BorderLayout.NORTH);

        JPanel details = new JPanel(new BorderLayout(0, 8));
        details.setOpaque(false);
        details.add(label("Étapes du trajet", 18, true, ENCRE), BorderLayout.NORTH);
        JPanel etapes = colonne(new JPanel());
        int ordre = 1;
        for (Liaison liaison : trajet.getEtapes()) {
            etapes.add(etape(ordre++, liaison));
            etapes.add(Box.createVerticalStrut(7));
        }
        if (trajet.estVide()) etapes.add(label("Vous êtes déjà au point d’arrivée.", 15, false, ENCRE));
        JScrollPane ascenseur = new JScrollPane(etapes, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ascenseur.getViewport().setBackground(FOND);
        ascenseur.setBorder(BorderFactory.createEmptyBorder());
        ascenseur.getVerticalScrollBar().setUnitIncrement(16);
        details.add(ascenseur, BorderLayout.CENTER);
        milieu.add(details, BorderLayout.CENTER);
        racine.add(milieu, BorderLayout.CENTER);

        JPanel pied = new JPanel(new BorderLayout(8, 0));
        pied.setOpaque(false);
        pied.add(label(String.format(Locale.FRANCE, "Dénivelé  +%,d m  /  −%,d m",
                trajet.getDeniveleMonte(), trajet.getDeniveleDescendu()), 14, false, ENCRE), BorderLayout.WEST);
        JButton retour = new JButton("Retour à la carte");
        retour.setBackground(PRUNE);
        retour.setForeground(Color.WHITE);
        retour.setOpaque(true);
        retour.setFocusPainted(true);
        retour.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        retour.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        retour.addActionListener(e -> fermer.run());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(retour);
        pied.add(actions, BorderLayout.EAST);
        racine.add(pied, BorderLayout.SOUTH);
        // la touche Échap ferme aussi la fenêtre
        racine.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"), "retour");
        racine.getActionMap().put("retour", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { fermer.run(); }
        });
        return racine;
    }

    /** Une ligne de la liste des étapes : numéro, nom, départ → arrivée et durée. */
    private static JPanel etape(int numero, Liaison liaison) {
        JPanel ligne = fondArrondi(Color.WHITE);
        ligne.setLayout(new BorderLayout(12, 0));
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
        ligne.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 13));
        JLabel index = label(Integer.toString(numero), 19, true, CarteDomaine.couleur(liaison));
        index.setHorizontalAlignment(JLabel.CENTER);
        index.setPreferredSize(new Dimension(38, 38));
        JPanel insigne = fondArrondi(new Color(0xECF3FB));
        insigne.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        insigne.add(index);
        ligne.add(insigne, BorderLayout.WEST);
        JPanel libelles = colonne(new JPanel());
        libelles.add(label(liaison.getId() + "  ·  " + liaison.getNom(), 15, true, ENCRE));
        libelles.add(label(liaison.getDepart().getNom() + " → " + liaison.getArrivee().getNom()
                + "  ·  " + liaison.getDescriptionType(), 13, false, new Color(0x49677C)));
        ligne.add(libelles, BorderLayout.CENTER);
        ligne.add(label(String.format(Locale.FRANCE, "%.0f min", liaison.getDuree()), 16, true, ENCRE),
                BorderLayout.EAST);
        return ligne;
    }

    /** Petite carte avec un titre et une valeur, par exemple « Durée : 9 min ». */
    private static JPanel indicateur(String titre, String valeur, int fond) {
        JPanel carte = colonne(fondArrondi(new Color(fond)));
        carte.setBorder(BorderFactory.createEmptyBorder(8, 12, 9, 12));
        carte.add(label(titre, 13, true, PRUNE));
        carte.add(label(valeur, 24, true, ENCRE));
        return carte;
    }

    /** Panneau avec un fond coloré aux coins arrondis. */
    private static JPanel fondArrondi(Color fond) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(fond);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 17, 17);
                g.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    /** Rend le panneau transparent et empile ses éléments de haut en bas. */
    private static JPanel colonne(JPanel panel) {
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    /** Crée un texte avec une taille, une graisse et une couleur. */
    private static JLabel label(String texte, int taille, boolean gras, Color couleur) {
        JLabel label = new JLabel(texte);
        label.setFont(new Font(Font.SANS_SERIF, gras ? Font.BOLD : Font.PLAIN, taille));
        label.setForeground(couleur);
        return label;
    }
}