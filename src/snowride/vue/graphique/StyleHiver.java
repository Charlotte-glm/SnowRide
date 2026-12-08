package snowride.vue.graphique;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Le style visuel de l'interface graphique : champs arrondis, listes déroulantes,
 * barres de défilement et dessin des flocons.
 * Ce n'est que de l'apparence, il n'y a aucune logique du projet ici.
 */
final class StyleHiver {
    private static final Color GIVRE = new Color(0xF1F7FD);
    private static final Color BORDURE = new Color(0xC8DDEC);
    private static final Color BLEU = new Color(0x2D648D);

    // classe utilitaire : on ne crée pas d'objet
    private StyleHiver() {
    }

    /** Dessine un flocon à 6 branches à la position (x, y). */
    static void flocon(Graphics2D graphics, double x, double y, double rayon, Color couleur) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.scale(rayon / 10, rayon / 10);
        g.setColor(couleur);
        g.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int branche = 0; branche < 6; branche++) {
            g.drawLine(0, 0, 0, -10);
            g.drawLine(0, -6, -3, -8);
            g.drawLine(0, -6, 3, -8);
            g.rotate(Math.PI / 3);
        }
        g.dispose();
    }

    /** Donne un fond blanc et un bord arrondi à un champ ou une liste déroulante. */
    static void champ(JComponent composant) {
        composant.setBackground(Color.WHITE);
        composant.setBorder(new BordureArrondie());
        if (composant instanceof JComboBox<?> liste) {
            liste.setUI(new MenuDeroulant());
            liste.setOpaque(false);
        }
    }

    /** Remplace la barre de défilement par une barre fine et arrondie, sans flèches. */
    static void defilement(JScrollPane panneau) {
        var barre = panneau.getVerticalScrollBar();
        barre.setPreferredSize(new Dimension(13, 30));
        barre.setUnitIncrement(16);
        barre.setUI(new BasicScrollBarUI() {
            @Override
            protected JButton createDecreaseButton(int direction) {
                return boutonMasque();
            }

            @Override
            protected JButton createIncreaseButton(int direction) {
                return boutonMasque();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(new Color(0xEAF3FA));
                g.fillRoundRect(r.x + 3, r.y + 2, Math.max(1, r.width - 6), Math.max(1, r.height - 4), 8, 8);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !c.isEnabled()) return;
                Graphics2D dessin = arrondi(g);
                dessin.setColor(isDragging || isThumbRollover() ? new Color(0x6593B4) : new Color(0x9CBAD1));
                dessin.fillRoundRect(r.x + 3, r.y + 2, Math.max(1, r.width - 6), Math.max(1, r.height - 4), 8, 8);
                dessin.dispose();
            }
        });
    }

    /** Bouton de taille 0, pour cacher les flèches de la barre de défilement. */
    private static JButton boutonMasque() {
        JButton bouton = new JButton();
        Dimension zero = new Dimension(0, 0);
        bouton.setPreferredSize(zero);
        bouton.setMinimumSize(zero);
        bouton.setMaximumSize(zero);
        return bouton;
    }

    /** Copie du pinceau avec l'anticrénelage activé (bords lisses). */
    private static Graphics2D arrondi(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }

    /** Bordure arrondie, bleue quand le champ est sélectionné. */
    private static final class BordureArrondie extends AbstractBorder {
        @Override
        public Insets getBorderInsets(Component c, Insets marges) {
            marges.set(3, 10, 3, 7);
            return marges;
        }

        @Override
        public void paintBorder(Component c, Graphics graphics, int x, int y, int w, int h) {
            Graphics2D g = arrondi(graphics);
            g.setColor(c.isFocusOwner() ? BLEU : BORDURE);
            g.drawRoundRect(x, y, w - 1, h - 1, 13, 13);
            g.dispose();
        }
    }

    /** Apparence personnalisée des listes déroulantes (fond, flèche, liste). */
    private static final class MenuDeroulant extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton fleche = new JButton() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = arrondi(graphics);
                    int x = getWidth() / 2, y = getHeight() / 2;
                    g.setColor(getModel().isRollover() ? new Color(0xD4E7F5) : new Color(0xE3EFF9));
                    g.fillRoundRect(x - 9, y - 9, 18, 18, 7, 7);
                    g.setColor(BLEU);
                    g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawPolyline(new int[]{x - 3, x, x + 3}, new int[]{y - 1, y + 2, y - 1}, 3);
                    g.dispose();
                }
            };
            fleche.setBorder(BorderFactory.createEmptyBorder());
            fleche.setContentAreaFilled(false);
            fleche.setRolloverEnabled(true);
            fleche.setPreferredSize(new Dimension(25, 23));
            return fleche;
        }

        @Override
        public void paint(Graphics graphics, JComponent composant) {
            Graphics2D g = arrondi(graphics);
            g.setColor(comboBox.isEnabled() ? GIVRE : new Color(0xF0F1F4));
            g.fillRoundRect(0, 0, composant.getWidth(), composant.getHeight(), 13, 13);
            g.dispose();
            super.paint(graphics, composant);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean focus) {
            // Le fond est peint sur toute la forme arrondie.
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle r, boolean focus) {
            Component valeur = comboBox.getRenderer().getListCellRendererComponent(
                    listBox, comboBox.getSelectedItem(), -1, false, false);
            valeur.setFont(comboBox.getFont());
            valeur.setForeground(comboBox.getForeground());
            if (valeur instanceof JComponent element) {
                boolean opaque = element.isOpaque();
                element.setOpaque(false);
                currentValuePane.paintComponent(g, element, comboBox, r.x, r.y, r.width, r.height, true);
                element.setOpaque(opaque);
            } else {
                currentValuePane.paintComponent(g, valeur, comboBox, r.x, r.y, r.width, r.height, true);
            }
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(BORDURE));
            popup.getList().setSelectionBackground(new Color(0xD8EBFA));
            popup.getList().setSelectionForeground(new Color(0x15344E));
            return popup;
        }
    }
}