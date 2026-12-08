package snowride.vue.graphique;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

import snowride.controleur.ControleurStation;
import snowride.exceptions.DonneesInvalidesException;
import snowride.modele.Installation;
import snowride.modele.Liaison;
import snowride.modele.Piste;
import snowride.modele.Niveau;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.TypeRemontee;
import snowride.modele.algo.AnalyseCapacite;
import snowride.modele.algo.Critere;
import snowride.modele.algo.CriteresRecherche;
import snowride.modele.algo.FlotMaximal;
import snowride.modele.algo.Itineraire;

/**
 * La fenêtre principale de l'interface graphique (extension du projet).
 * À gauche la carte du domaine, à droite trois onglets : Itinéraire,
 * Gestionnaire et Capacités. C'est une autre vue du MVC : elle utilise le même
 * ControleurStation et les mêmes algorithmes que la console, sans les recopier.
 */
public final class InterfaceSnowRide extends JPanel {
    private static final Color FOND = new Color(0xECF4FB);
    private static final Color CARTE = new Color(0xFCFEFF);
    private static final Color ENCRE = CarteDomaine.ENCRE;
    private static final Color PRUNE = new Color(0x164C77);
    private static final Color DISCRET = new Color(0x4D6B80);
    private static final Color BORDURE = new Color(0xCEDFEE);
    private static final Color ERREUR = new Color(0x973E45);

    // le contrôleur qui fait tous les calculs
    private final ControleurStation station;
    private final CarteDomaine carte = new CarteDomaine(this::selectionnerSurCarte);
    private final JLabel nomDomaine = texte(" ", 28, true);
    private final JLabel etatDomaine = texte(" ", 15, false);
    private final JLabel statut = texte(" ", 14, false);
    // en-tête : choix du domaine à charger
    private final JComboBox<Source> sources = new JComboBox<>();
    private final JCheckBox jeuxDeTest = new JCheckBox("Jeux de test");
    // onglet Itinéraire
    private final JComboBox<Point> depart = new JComboBox<>();
    private final JComboBox<Point> arrivee = new JComboBox<>();
    private final JComboBox<Critere> objectif = new JComboBox<>(Critere.values());
    private final JComboBox<Niveau> niveau = new JComboBox<>(Niveau.values());
    private final JComboBox<String> modeRecherche = new JComboBox<>(
            new String[]{"Itinéraire", "Multicritère", "Parcours de glisse"});
    // poids du mode multicritère (valeurs par défaut 1, 2 et 5)
    private final JTextField poidsTemps = new JTextField("1");
    private final JTextField poidsDistance = new JTextField("2");
    private final JTextField poidsRemontees = new JTextField("5");
    private final JPanel choixPoids = colonne();
    private final JTextField exclusions = new JTextField();
    private final JTextField elementsEvites = new JTextField();
    // réglages du parcours de glisse
    private final JTextField descentes = new JTextField("2");
    private final JTextField dureeMax = new JTextField();
    private final JTextField longueurMin = new JTextField();
    private final JCheckBox retour = new JCheckBox("Retour au départ");
    private final JPanel choixItineraire = colonne();
    private final JPanel choixGlisse = colonne();
    // onglets Gestionnaire et Capacités
    private final JComboBox<Element> elements = new JComboBox<>();
    private final JComboBox<Point> reference = new JComboBox<>();
    private final JComboBox<Remontee> remontees = new JComboBox<>();
    private final JComboBox<Point> departFlot = new JComboBox<>();
    private final JComboBox<Point> arriveeFlot = new JComboBox<>();
    private final JTextField nouvelleCapacite = new JTextField();
    private final JCheckBox parallele = new JCheckBox("Ajouter une ligne parallèle");
    // zone où s'affichent les résultats
    private final JTextArea resultat = new JTextArea(8, 24);
    // sur la carte, le prochain clic choisit le départ (true) ou l'arrivée (false)
    private boolean choisirDepart = true;

    /** Construit toute la fenêtre et affiche le domaine actuel du contrôleur. */
    public InterfaceSnowRide(ControleurStation station) {
        this.station = station;
        setLayout(new BorderLayout(0, 15));
        setBackground(FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        setPreferredSize(new Dimension(1280, 840));
        add(construireEntete(), BorderLayout.NORTH);
        add(construireEspace(), BorderLayout.CENTER);
        add(statut, BorderLayout.SOUTH);
        actualiserSources();
        actualiserDomaine();
    }

    /** Bandeau du haut : titre SnowRide, choix du domaine, bouton Charger et case Jeux de test. */
    private JComponent construireEntete() {
        JPanel entete = new JPanel(new BorderLayout(20, 0)) {
            @Override
            public Dimension getPreferredSize() {
                Dimension taille = super.getPreferredSize();
                if (InterfaceSnowRide.this.getWidth() > 0 && InterfaceSnowRide.this.getWidth() < 850) {
                    taille.height = 151;
                }
                return taille;
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                float largeur = getWidth(), hauteur = getHeight();
                g.clip(new RoundRectangle2D.Float(0, 0, largeur, hauteur, 30, 30));
                g.setPaint(new GradientPaint(0, 0, new Color(0x102C49), largeur, hauteur, new Color(0x366687)));
                g.fillRect(0, 0, getWidth(), getHeight());
                dessinerCretes(g, largeur, hauteur);
                g.dispose();
            }
        };
        entete.setOpaque(false);
        entete.setBorder(BorderFactory.createEmptyBorder(11, 19, 12, 14));
        var titre = colonne();
        JLabel marque = texte("SnowRide", 40, true);
        marque.setIcon(new javax.swing.Icon() {
            @Override public int getIconWidth() { return 36; }
            @Override public int getIconHeight() { return 36; }
            @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(0x235C91));
                g.fillRoundRect(x, y, 36, 36, 14, 14);
                g.translate(x + 18, y + 18);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 6; i++) {
                    g.rotate(Math.PI / 3);
                    g.drawLine(0, 0, 0, -11);
                    g.drawLine(0, -7, -3, -9);
                    g.drawLine(0, -7, 3, -9);
                }
                g.dispose();
            }
        });
        marque.setIconTextGap(12);
        marque.setForeground(Color.WHITE);
        titre.add(marque);
        JLabel secondaire = texte("Plan des pistes et itinéraires", 15, false);
        secondaire.setForeground(new Color(0xC5DEEE));
        titre.add(secondaire);
        entete.add(titre, BorderLayout.WEST);

        var actions = transparent(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 10));
        styliserChamp(sources);
        sources.setPreferredSize(new Dimension(275, 36));
        sources.getAccessibleContext().setAccessibleName("Domaine ou jeu de test à charger");
        actions.add(sources);
        actions.add(action("Charger", false, this::chargerDomaine));
        jeuxDeTest.setOpaque(false);
        jeuxDeTest.setFont(police(14, false));
        jeuxDeTest.setForeground(Color.WHITE);
        jeuxDeTest.addActionListener(e -> actualiserSources());
        actions.add(jeuxDeTest);
        entete.add(actions, BorderLayout.EAST);
        entete.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                boolean compact = entete.getWidth() < 806;
                String cote = compact ? BorderLayout.SOUTH : BorderLayout.EAST;
                if (cote.equals(((BorderLayout) entete.getLayout()).getConstraints(actions))) return;
                entete.remove(actions);
                entete.add(actions, cote);
                ((java.awt.FlowLayout) actions.getLayout()).setAlignment(compact
                        ? java.awt.FlowLayout.LEFT : java.awt.FlowLayout.RIGHT);
                sources.setPreferredSize(new Dimension(compact ? 172 : 275, 36));
                entete.revalidate();
            }
        });
        return entete;
    }

    /** Dessine les montagnes et les flocons du bandeau. */
    private static void dessinerCretes(Graphics2D g, float largeur, float hauteur) {
        g.setColor(new Color(0x68A7D1E8, true));
        for (int i = 0; i < 21; i++) {
            double x = largeur * (.31 + (i * 43 % 193) / 550.0);
            double y = hauteur * (.06 + (i * 29 % 79) / 150.0);
            g.fill(new java.awt.geom.Ellipse2D.Double(x, y, 2 + i % 2, 2 + i % 2));
        }
        Path2D crete = new Path2D.Float();
        crete.moveTo(largeur * .22, hauteur);
        crete.lineTo(largeur * .41, hauteur * .34);
        crete.lineTo(largeur * .47, hauteur * .57);
        crete.lineTo(largeur * .58, hauteur * .19);
        crete.lineTo(largeur * .69, hauteur * .60);
        crete.lineTo(largeur * .73, hauteur * .47);
        crete.lineTo(largeur * .86, hauteur);
        crete.closePath();
        g.setPaint(new GradientPaint(0, hauteur * .2f, new Color(0x8BBEE9), 0, hauteur, new Color(0x294E71)));
        g.fill(crete);
        for (double[] point : new double[][]{{.30,.23,7},{.37,.64,5},{.46,.18,8},
                {.51,.45,5},{.61,.12,6},{.68,.71,7},{.74,.23,4}}) {
            StyleHiver.flocon(g, point[0] * largeur, point[1] * hauteur, point[2],
                    new Color(0xB7EAF7FF, true));
        }
    }

    /** Partie principale : la carte avec sa légende à gauche, les onglets à droite. */
    private JComponent construireEspace() {
        var espace = transparent(new BorderLayout(16, 0));
        JPanel plan = panneau();
        plan.setLayout(new BorderLayout(0, 12));
        var titre = colonne();
        titre.add(nomDomaine);
        etatDomaine.setForeground(DISCRET);
        titre.add(etatDomaine);
        JPanel barreCarte = transparent(new BorderLayout(8, 0));
        barreCarte.add(titre, BorderLayout.CENTER);
        barreCarte.add(construireZoom(), BorderLayout.EAST);
        plan.add(barreCarte, BorderLayout.NORTH);
        carte.setBorder(BorderFactory.createLineBorder(BORDURE));
        plan.setPreferredSize(new Dimension(590, 445));
        plan.add(carte, BorderLayout.CENTER);
        var pied = colonne();
        JPanel legende = transparent(new GridLayout(0, 4, 5, 5));
        for (var item : List.of(
                pastille("Verte", CarteDomaine.VERTE, 0xDDF3E4),
                pastille("Bleue", CarteDomaine.BLEUE, 0xE2EEFF),
                pastille("Rouge", CarteDomaine.ROUGE, 0xFBE3EC),
                pastille("Noire", CarteDomaine.NOIRE, 0xEAE6F0),
                pastille("Remontée", CarteDomaine.REMONTEE, 0xEEE3FF),
                pastille("Fermée", CarteDomaine.FERMEE, 0xEFEAF3),
                pastille("Trajet choisi", CarteDomaine.HALO.darker().darker(), 0xFFF0CB))) {
            legende.add(item);
        }
        legende.setAlignmentX(Component.LEFT_ALIGNMENT);
        legende.setMaximumSize(new Dimension(Integer.MAX_VALUE, legende.getPreferredSize().height));
        pied.add(legende);
        pied.add(Box.createVerticalStrut(7));
        JPanel aideCarte = transparent(new BorderLayout(8, 0));
        aideCarte.add(texte("Cliquez sur les points · Molette : zoom · Glissez pour déplacer", 13, false),
                BorderLayout.CENTER);
        aideCarte.setAlignmentX(Component.LEFT_ALIGNMENT);
        aideCarte.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        pied.add(aideCarte);
        plan.add(pied, BorderLayout.SOUTH);
        espace.add(plan, BorderLayout.CENTER);

        JPanel outils = panneau();
        outils.setPreferredSize(new Dimension(417, 580));
        JCheckBox pleinPlan = new JCheckBox("Carte agrandie");
        pleinPlan.setOpaque(false);
        pleinPlan.setFont(police(13, true));
        pleinPlan.setForeground(ENCRE);
        pleinPlan.addActionListener(e -> {
            outils.setVisible(!pleinPlan.isSelected());
            espace.revalidate();
            espace.repaint();
        });
        aideCarte.add(pleinPlan, BorderLayout.EAST);
        outils.setLayout(new BorderLayout(0, 10));
        JTabbedPane onglets = new JTabbedPane();
        onglets.setFont(police(14, true));
        onglets.setForeground(ENCRE);
        onglets.setOpaque(false);
        onglets.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(8, 13, 8, 13);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                tabAreaInsets = new Insets(1, 0, 8, 0);
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics graphics, int position, int index, int x, int y,
                                              int largeur, int hauteur, boolean choisi) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(choisi ? new Color(0xD5E9FC) : new Color(0xEDF3F9));
                g.fillRoundRect(x, y, largeur - 4, hauteur, 16, 16);
                g.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int position, int index, int x, int y,
                                          int largeur, int hauteur, boolean choisi) {}

            @Override
            protected void paintContentBorder(Graphics g, int position, int index) {}
        });
        JPanel recherche = transparent(new BorderLayout(0, 5));
        recherche.add(defilement(construireRecherche()), BorderLayout.CENTER);
        recherche.add(action("Calculer le trajet", true, this::rechercher), BorderLayout.SOUTH);
        onglets.addTab("Itinéraire", recherche);
        onglets.addTab("Gestionnaire", defilement(construireGestion()));
        onglets.addTab("Capacités", defilement(construireCapacites()));
        outils.add(onglets, BorderLayout.CENTER);
        var sortie = colonne();
        sortie.add(texte("Résultat", 17, true));
        sortie.add(Box.createVerticalStrut(5));
        resultat.setEditable(false);
        resultat.setLineWrap(true);
        resultat.setWrapStyleWord(true);
        resultat.setFont(police(15, false));
        resultat.setForeground(ENCRE);
        resultat.setBackground(new Color(0xEAF3FC));
        resultat.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
        resultat.setText("Lancez une recherche pour afficher le résultat.");
        JScrollPane cadre = new JScrollPane(resultat);
        cadre.setPreferredSize(new Dimension(330, 151));
        StyleHiver.defilement(cadre);
        cadre.setBorder(BorderFactory.createLineBorder(BORDURE));
        sortie.add(cadre);
        outils.add(sortie, BorderLayout.SOUTH);
        espace.add(outils, BorderLayout.EAST);
        JScrollPane compact = new JScrollPane(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        compact.setBorder(BorderFactory.createEmptyBorder());
        compact.getViewport().setOpaque(false);
        compact.setOpaque(false);
        StyleHiver.defilement(compact);
        JButton reglages = action("Réglages ↓", false, () -> {
            pleinPlan.setSelected(false);
            outils.setVisible(true);
            espace.revalidate();
            javax.swing.SwingUtilities.invokeLater(() ->
                    compact.getVerticalScrollBar().setValue(outils.getY()));
        });
        reglages.setVisible(false);
        aideCarte.add(reglages, BorderLayout.WEST);
        JPanel zoneAdaptative = new JPanel(new BorderLayout()) {
            private boolean dispositionCompacte;

            @Override
            public void doLayout() {
                boolean etroit = getWidth() < 806;
                if (etroit != dispositionCompacte) {
                    dispositionCompacte = etroit;
                    reglages.setVisible(etroit);
                    removeAll();
                    BorderLayout disposition = (BorderLayout) espace.getLayout();
                    disposition.setVgap(etroit ? 12 : 0);
                    espace.removeAll();
                    espace.add(plan, etroit ? BorderLayout.NORTH : BorderLayout.CENTER);
                    espace.add(outils, etroit ? BorderLayout.CENTER : BorderLayout.EAST);
                    if (etroit) {
                        compact.setViewportView(espace);
                        add(compact, BorderLayout.CENTER);
                    } else {
                        compact.setViewportView(null);
                        add(espace, BorderLayout.CENTER);
                    }
                }
                if (etroit) {
                    int largeur = Math.max(1, getWidth() - compact.getVerticalScrollBar().getPreferredSize().width);
                    Dimension taille = new Dimension(largeur, outils.isVisible() ? 1060 : 445);
                    if (!taille.equals(espace.getPreferredSize())) espace.setPreferredSize(taille);
                } else if (espace.isPreferredSizeSet()) {
                    espace.setPreferredSize(null);
                }
                super.doLayout();
            }
        };
        zoneAdaptative.setOpaque(false);
        zoneAdaptative.add(espace, BorderLayout.CENTER);
        return zoneAdaptative;
    }

    /** Petit badge coloré de la légende (Verte, Bleue, Remontée...). */
    private static JLabel pastille(String nom, Color couleur, int fond) {
        JLabel badge = texte("●  " + nom, 13, true);
        badge.setForeground(couleur);
        badge.setBackground(new Color(fond));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 6));
        return badge;
    }

    /** Boutons de zoom (−, +, Centrer) au-dessus de la carte. */
    private JComponent construireZoom() {
        JPanel zoom = transparent(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 5, 0));
        JButton diminuer = action("−", false, () -> carte.zoomer(.8));
        diminuer.getAccessibleContext().setAccessibleName("Réduire le zoom");
        JButton agrandir = action("+", false, () -> carte.zoomer(1.25));
        agrandir.getAccessibleContext().setAccessibleName("Agrandir le zoom");
        JLabel taux = texte("100 %", 13, true);
        taux.setHorizontalAlignment(JLabel.CENTER);
        taux.setPreferredSize(new Dimension(46, 28));
        carte.addPropertyChangeListener("zoom", e ->
                taux.setText(Math.round(100 * (Double) e.getNewValue()) + " %"));
        zoom.add(diminuer);
        zoom.add(taux);
        zoom.add(agrandir);
        zoom.add(action("Centrer", false, carte::recentrer));
        return zoom;
    }

    /**
     * Onglet Itinéraire : mode (itinéraire, multicritère ou glisse), départ, arrivée,
     * critère et filtres. Les champs affichés changent selon le mode choisi.
     */
    private JPanel construireRecherche() {
        var form = formulaire();
        form.add(deuxChamps("Mode", modeRecherche, "Départ", depart));
        choixItineraire.add(deuxChamps("Arrivée", arrivee, "Critère", objectif));
        form.add(choixItineraire);
        JLabel sousTitre = texte("Poids des critères", 15, true);
        choixPoids.add(sousTitre);
        choixPoids.add(Box.createVerticalStrut(4));
        JPanel lignePoids = transparent(new GridLayout(1, 3, 7, 0));
        lignePoids.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel temps = colonne(), distance = colonne(), remontees = colonne();
        champ(temps, "Durée / min", poidsTemps);
        champ(distance, "Distance / km", poidsDistance);
        champ(remontees, "Par remontée", poidsRemontees);
        lignePoids.add(temps);
        lignePoids.add(distance);
        lignePoids.add(remontees);
        lignePoids.setMaximumSize(new Dimension(Integer.MAX_VALUE, lignePoids.getPreferredSize().height));
        choixPoids.add(lignePoids);
        choixPoids.add(texte("Mets 0 pour ignorer un critère.", 12, false));
        choixPoids.add(Box.createVerticalStrut(7));
        choixPoids.setVisible(false);
        form.add(choixPoids);
        champ(choixGlisse, "Nombre de descentes", descentes);
        champ(choixGlisse, "Durée maximale (min)", dureeMax);
        champ(choixGlisse, "Longueur min. par descente (m)", longueurMin);
        retour.setOpaque(false);
        retour.setFont(police(14, false));
        choixGlisse.add(retour);
        choixGlisse.setVisible(false);
        form.add(choixGlisse);
        niveau.setSelectedItem(Niveau.NOIRE);
        champ(form, "Niveau maximum", niveau);
        exclusions.setToolTipText("Exemple : TELESKI, TELESIEGE");
        elementsEvites.setToolTipText("Exemple : P4, R1");
        form.add(deuxChamps("Types exclus", exclusions, "Éléments à éviter", elementsEvites));
        modeRecherche.addActionListener(e -> {
            boolean glisse = estGlisse();
            choixGlisse.setVisible(glisse);
            choixItineraire.setVisible(!glisse);
            choixPoids.setVisible(estPondere());
            objectif.getParent().setVisible(!estPondere());
            carte.surligner(List.of());
            marquerCarte();
            form.revalidate();
        });
        depart.addActionListener(e -> marquerCarte());
        arrivee.addActionListener(e -> marquerCarte());
        return form;
    }

    /** Onglet Gestionnaire : consulter l'état, ouvrir/fermer, accessibilité, sauvegarde. */
    private JPanel construireGestion() {
        var form = formulaire();
        form.add(action("Consulter l’état du domaine", false, this::afficherEtat));
        champ(form, "Installation ou équipement", elements);
        var etats = transparent(new GridLayout(1, 2, 8, 0));
        etats.add(action("Ouvrir", false, () -> changerEtat(true)));
        etats.add(action("Fermer", false, () -> changerEtat(false)));
        form.add(etats);
        champ(form, "Point de référence", reference);
        form.add(action("Points accessibles", false, () ->
                afficherPoints("Points accessibles", station.pointsAccessibles(id(reference)))));
        form.add(Box.createVerticalStrut(5));
        form.add(action("Simuler la fermeture", false, this::simulerFermeture));
        form.add(Box.createVerticalStrut(5));
        form.add(action("Sauvegarder l’état", true, () ->
                afficherResultat("État enregistré dans\n" + station.sauvegarderEtat())));
        return form;
    }

    /** Onglet Capacités : flot maximal, charge des remontées et simulation de capacité. */
    private JPanel construireCapacites() {
        var form = formulaire();
        champ(form, "Départ", departFlot);
        champ(form, "Arrivée", arriveeFlot);
        form.add(action("Flot maximal et goulots", true, () ->
                afficherResultat(formaterFlot(station.flotMaximal(id(departFlot), id(arriveeFlot))))));
        form.add(Box.createVerticalStrut(5));
        form.add(action("Charge estimée des remontées", false, () ->
                afficherResultat(formaterCharges(station.bilanCapacite()))));
        champ(form, "Remontée à simuler", remontees);
        remontees.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> liste, Object valeur,
                                                          int index, boolean selection, boolean focus) {
                Object texte = valeur instanceof Remontee r ? r.getId() + " · " + r.getNom() : valeur;
                return super.getListCellRendererComponent(liste, texte, index, selection, focus);
            }
        });
        champ(form, "Capacité simulée (skieurs/h)", nouvelleCapacite);
        parallele.setOpaque(false);
        parallele.setFont(police(14, false));
        form.add(parallele);
        form.add(action("Comparer avant et après", false, this::simulerCapacite));
        return form;
    }

    /** Remplit la liste des domaines (ou des jeux de test si la case est cochée). */
    private void actualiserSources() {
        sources.removeAllItems();
        boolean tests = jeuxDeTest.isSelected();
        try {
            for (String nom : station.domainesDisponibles(tests)) {
                Source source = new Source(nom, tests);
                sources.addItem(source);
                if (nom.equals(station.nomDuDomaine())) {
                    sources.setSelectedItem(source);
                }
            }
            statut.setForeground(DISCRET);
            statut.setText(sources.getItemCount() == 0 ? "Aucun dossier à charger." : " ");
        } catch (DonneesInvalidesException e) {
            signaler(e.getMessage());
        }
    }

    /** Charge le domaine choisi dans la liste ; en cas d'erreur l'ancien domaine reste affiché. */
    private void chargerDomaine() throws DonneesInvalidesException {
        Source source = (Source) sources.getSelectedItem();
        if (source == null) {
            signaler("Sélectionnez un dossier à charger.");
            return;
        }
        station.chargerDomaine(source.nom(), source.test());
        actualiserDomaine();
        var isoles = station.pointsIsoles();
        afficherResultat(isoles.isEmpty() ? "Domaine chargé."
                : "Domaine chargé. Points isolés : " + String.join(", ", isoles.stream().map(Point::getNom).toList()));
    }

    /** Met à jour les listes de points et redessine la carte après un changement de domaine. */
    private void actualiserDomaine() {
        List<Point> points = List.copyOf(station.points());
        remplirPoints(depart, points, "S", 0);
        remplirPoints(arrivee, points, "V", 1);
        remplirPoints(reference, points, "V", 0);
        remplirPoints(departFlot, points, "V", 0);
        remplirPoints(arriveeFlot, points, "S", 1);
        choisirDepart = true;
        var installations = new ArrayList<>(station.installationsOuvertes());
        installations.addAll(station.installationsFermees());
        List<Liaison> liaisons = new ArrayList<>();
        for (Installation installation : installations) {
            if (installation instanceof Piste piste) liaisons.addAll(piste.getTroncons());
            else if (installation instanceof Remontee remontee) liaisons.add(remontee);
        }
        carte.charger(points, liaisons);
        marquerCarte();
        actualiserEtat();
    }

    /** Met à jour le nombre d'installations ouvertes/fermées et les listes d'éléments. */
    private void actualiserEtat() {
        nomDomaine.setText(station.nomDuDomaine());
        etatDomaine.setText(station.points().size() + " points   ·   "
                + station.installationsOuvertes().size() + " installations ouvertes   ·   "
                + station.installationsFermees().size() + " fermées");
        String precedent = elements.getSelectedItem() instanceof Element e ? e.id() : null;
        Remontee ancienne = (Remontee) remontees.getSelectedItem();
        elements.removeAllItems();
        remontees.removeAllItems();
        var installations = new ArrayList<>(station.installationsOuvertes());
        installations.addAll(station.installationsFermees());
        for (Installation installation : installations) {
            Element element = new Element(installation.getId(), installation.getNom(), true);
            elements.addItem(element);
            if (element.id().equals(precedent)) elements.setSelectedItem(element);
            if (installation instanceof Remontee r) {
                remontees.addItem(r);
                if (r.equals(ancienne)) remontees.setSelectedItem(r);
            }
        }
        for (var equipement : station.equipements()) {
            Element element = new Element(equipement.getId(), equipement.getNom(), false);
            elements.addItem(element);
            if (element.id().equals(precedent)) elements.setSelectedItem(element);
        }
        carte.repaint();
    }

    /**
     * Lance la recherche selon le mode choisi (itinéraire, multicritère ou glisse),
     * surligne le trajet sur la carte, affiche le résumé et ouvre la fenêtre de détail.
     */
    private void rechercher() throws Exception {
        boolean glisse = estGlisse();
        PoidsRecherche poids = estPondere() ? lirePoids() : null;
        CriteresRecherche criteres = new CriteresRecherche(glisse ? Critere.DUREE
                : (Critere) objectif.getSelectedItem());
        criteres.setNiveauMax((Niveau) niveau.getSelectedItem());
        for (String type : valeurs(exclusions)) criteres.exclureType(TypeRemontee.depuisTexte(type));
        for (String element : valeurs(elementsEvites)) station.ajouterInstallationAEviter(criteres, element);
        Itineraire trajet;
        if (glisse) {
            criteres.setNbDescentes(Integer.parseInt(descentes.getText().strip()));
            criteres.setRetourAuDepart(retour.isSelected());
            if (!dureeMax.getText().isBlank()) {
                double duree = Double.parseDouble(dureeMax.getText().strip().replace(',', '.'));
                if (!Double.isFinite(duree)) throw new IllegalArgumentException("La durée doit être finie.");
                criteres.setDureeMax(duree);
            }
            if (!longueurMin.getText().isBlank()) {
                criteres.setLongueurMinDescente(Integer.parseInt(longueurMin.getText().strip()));
            }
            trajet = station.rechercherParcours(id(depart), criteres);
        } else if (poids != null) {
            trajet = station.rechercherPondere(id(depart), id(arrivee), criteres,
                    poids.temps(), poids.distance(), poids.remontees());
        } else {
            trajet = station.rechercherItineraire(id(depart), id(arrivee), criteres);
        }
        carte.surligner(trajet.getEtapes());
        carte.marquer(trajet.getDepart().getId(), trajet.getArrivee().getId());
        List<String> lignes = new ArrayList<>();
        lignes.add(trajet.getDepart().getNom() + " → " + trajet.getArrivee().getNom());
        lignes.add(String.format(Locale.FRANCE, "Total : %.0f min, %d m · %d remontée(s)%s",
                trajet.getDureeTotale(), trajet.getLongueurTotale(), trajet.getNbRemontees(),
                glisse ? " · " + criteres.getNbDescentes() + " descente(s)" : ""));
        for (var liaison : trajet.getEtapes()) {
            lignes.add(String.format(Locale.FRANCE, "%s · %s → %s · %.0f min", liaison.getId(),
                    liaison.getDepart().getNom(), liaison.getArrivee().getNom(), liaison.getDuree()));
        }
        lignes.add("Dénivelé : +" + trajet.getDeniveleMonte() + " m / −" + trajet.getDeniveleDescendu() + " m");
        String score = poids == null ? "" : poids.resume(trajet);
        if (!score.isEmpty()) lignes.add(2, score);
        afficherResultat(String.join("\n", lignes));
        FenetreTrajet.ouvrir(this, trajet, glisse ? criteres.getNbDescentes() : 0, score);
    }

    /** Affiche la liste des installations ouvertes, fermées et des équipements. */
    private void afficherEtat() {
        List<String> lignes = new ArrayList<>();
        lignes.add("Installations ouvertes");
        station.installationsOuvertes().forEach(i -> lignes.add(i.getId() + " · " + i.getNom()
                + (i instanceof Remontee r ? " · " + r.getCapacite() + " skieurs/h" : "")));
        lignes.add("\nInstallations fermées");
        if (station.installationsFermees().isEmpty()) lignes.add("Aucune.");
        station.installationsFermees().forEach(i -> lignes.add(i.getId() + " · " + i.getNom()));
        lignes.add("\nÉquipements");
        station.equipements().forEach(e -> lignes.add(e.getId() + " · " + e.getNom() + " · "
                + e.getPoint().getNom() + (e.estDisponible() ? " · ouvert" : " · fermé")));
        afficherResultat(String.join("\n", lignes));
    }

    /** Ouvre ou ferme l'élément choisi puis met l'affichage à jour. */
    private void changerEtat(boolean ouvrir) throws Exception {
        Element element = elementChoisi();
        String nom = station.modifierEtat(element.id(), ouvrir);
        carte.surligner(List.of());
        actualiserEtat();
        afficherResultat(nom + (ouvrir ? " · état ouvert" : " · état fermé"));
    }

    /** Affiche les points qui deviendraient inaccessibles si on fermait l'élément choisi. */
    private void simulerFermeture() throws Exception {
        Element element = elementChoisi();
        if (!element.installation()) {
            afficherResultat("La fermeture d’un équipement ne change pas l’accès aux pistes.");
            return;
        }
        afficherPoints("Points qui deviendraient inaccessibles",
                station.simulerFermeture(id(reference), element.id()));
    }

    /** Affiche une liste de noms de points avec un titre. */
    private void afficherPoints(String titre, Collection<Point> points) {
        afficherResultat(titre + " (" + points.size() + ")"
                + (points.isEmpty() ? "\nAucun." : "\n" + String.join("\n", points.stream().map(Point::getNom).toList())));
    }

    /** Compare le flot et la charge avant/après une nouvelle capacité (ou une ligne parallèle). */
    private void simulerCapacite() throws Exception {
        Remontee remontee = (Remontee) remontees.getSelectedItem();
        if (remontee == null) throw new IllegalArgumentException("Sélectionnez une remontée.");
        var bilan = station.simulerCapacite(id(departFlot), id(arriveeFlot), remontee.getId(),
                Integer.parseInt(nouvelleCapacite.getText().strip()), parallele.isSelected());
        afficherResultat("État actuel\n" + formaterFlot(bilan.flotAvant()) + "\n"
                + formaterCharges(bilan.chargeAvant()) + "\n\nScénario simulé\n"
                + formaterFlot(bilan.flotApres()) + "\n" + formaterCharges(bilan.chargeApres()));
    }

    /** Met le résultat du flot maximal en texte (valeur et goulots). */
    private String formaterFlot(FlotMaximal flot) {
        if (flot.estIllimite()) return "Flot illimité dans le modèle · trajet uniquement par les pistes.";
        var coupe = flot.getCoupeMinimale().stream().map(Remontee::getId).toList();
        return "Flot maximal : " + flot.getValeur() + " skieurs/h"
                + (coupe.isEmpty() ? "" : "\nGoulots : " + String.join(", ", coupe));
    }

    /** Met la charge des remontées en texte, avec saturée / à surveiller / disponible. */
    private String formaterCharges(AnalyseCapacite.Bilan bilan) {
        if (bilan.charges().isEmpty()) return "Aucun flux à analyser. Chargez le Domaine d’exemple pour essayer.";
        List<String> lignes = new ArrayList<>();
        lignes.add("Charge estimée des remontées");
        for (var charge : bilan.charges()) {
            double taux = charge.pourcentage();
            String etat = !charge.ouverte() ? "fermée" : taux >= 100 ? "saturée"
                    : taux >= 80 ? "à surveiller" : "disponible";
            lignes.add(String.format(Locale.FRANCE, "%s · %d / %d skieurs/h · %.0f %% · %s",
                    charge.id(), charge.skieurs(), charge.capacite(), taux, etat));
        }
        for (var groupe : bilan.groupesSansItineraire()) {
            lignes.add(groupe.depart().getNom() + " → " + groupe.arrivee().getNom()
                    + " · aucun trajet pour " + groupe.nombre() + " skieurs/h");
        }
        return String.join("\n", lignes);
    }

    /** Appelée quand on clique un point sur la carte : il devient le départ, puis l'arrivée. */
    private void selectionnerSurCarte(Point point) {
        if (estGlisse() || choisirDepart) {
            depart.setSelectedItem(point);
            choisirDepart = false;
        } else {
            arrivee.setSelectedItem(point);
            choisirDepart = true;
        }
        carte.surligner(List.of());
        marquerCarte();
    }

    /** Montre sur la carte le départ et l'arrivée sélectionnés. */
    private void marquerCarte() {
        Point d = (Point) depart.getSelectedItem();
        Point a = (Point) arrivee.getSelectedItem();
        carte.marquer(d == null ? null : d.getId(), estGlisse() || a == null ? null : a.getId());
    }

    /** Vrai si le mode « Parcours de glisse » est choisi. */
    private boolean estGlisse() {
        return modeRecherche.getSelectedIndex() == 2;
    }

    /** Vrai si le mode « Multicritère » est choisi. */
    private boolean estPondere() {
        return modeRecherche.getSelectedIndex() == 1;
    }

    /** Lit les trois poids du multicritère, erreur claire si ce ne sont pas des entiers. */
    private PoidsRecherche lirePoids() {
        try {
            return new PoidsRecherche(Integer.parseInt(poidsTemps.getText().strip()),
                    Integer.parseInt(poidsDistance.getText().strip()), Integer.parseInt(poidsRemontees.getText().strip()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Saisis trois poids entiers, par exemple 1, 2 et 5.", e);
        }
    }

    /** Les trois poids du multicritère (temps, distance, remontées). */
    private record PoidsRecherche(int temps, int distance, int remontees) {
        /** Calcule le score total du trajet avec ces poids et le met en texte. */
        String resume(Itineraire trajet) {
            double total = temps * trajet.getDureeTotale() + distance * (trajet.getLongueurTotale() / 1000.0)
                    + (double) remontees * trajet.getNbRemontees();
            return String.format(Locale.FRANCE, "Score %.2f  ·  %d × min + %d × km + %d × remontées",
                    total, temps, distance, remontees);
        }
    }

    /** L'installation ou l'équipement choisi dans la liste (erreur si rien n'est choisi). */
    private Element elementChoisi() {
        Element element = (Element) elements.getSelectedItem();
        if (element == null) throw new IllegalArgumentException("Sélectionnez une installation ou un équipement.");
        return element;
    }

    /** Remplit une liste de points et sélectionne un point par défaut. */
    private static void remplirPoints(JComboBox<Point> liste, List<Point> points, String defaut, int repli) {
        liste.removeAllItems();
        points.forEach(liste::addItem);
        if (!points.isEmpty()) {
            liste.setSelectedItem(points.stream().filter(p -> p.getId().equals(defaut)).findFirst()
                    .orElse(points.get(Math.min(repli, points.size() - 1))));
        }
    }

    /** Identifiant du point choisi dans une liste. */
    private static String id(JComboBox<Point> choix) {
        Point point = (Point) choix.getSelectedItem();
        if (point == null) throw new IllegalArgumentException("Sélectionnez un point.");
        return point.getId();
    }

    /** Découpe le texte d'un champ en valeurs séparées par des virgules ou des espaces. */
    private static List<String> valeurs(JTextField champ) {
        return champ.getText().isBlank() ? List.of() : List.of(champ.getText().strip().split("[,;\\s]+"));
    }

    /** Affiche un résultat dans la zone Résultat. */
    private void afficherResultat(String message) {
        resultat.setText(message);
        resultat.setCaretPosition(0);
        statut.setText(" ");
    }

    /** Affiche un message d'erreur (en rouge dans la barre du bas). */
    private void signaler(String message) {
        resultat.setText(message);
        resultat.setCaretPosition(0);
        statut.setForeground(ERREUR);
        statut.setText(message);
    }

    /**
     * Crée un bouton arrondi qui lance l'action donnée.
     * Si l'action lance une exception, le message s'affiche au lieu de planter.
     */
    private JButton action(String libelle, boolean principale, Action action) {
        JButton bouton = new JButton(libelle) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fond = principale ? PRUNE : new Color(0xE2EDF9);
                boolean actif = getModel().isRollover() || getModel().isPressed();
                g.setColor(actif ? (principale ? new Color(0x0B3557) : new Color(0xC9E0F5)) : fond);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
                if (isFocusOwner()) {
                    g.setColor(principale ? Color.WHITE : PRUNE);
                    g.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 9, 9);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        bouton.setForeground(principale ? Color.WHITE : ENCRE);
        bouton.setFont(police(14, true));
        bouton.setRolloverEnabled(true);
        bouton.setContentAreaFilled(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        bouton.setAlignmentX(Component.LEFT_ALIGNMENT);
        bouton.addActionListener(e -> {
            try {
                action.executer();
            } catch (NumberFormatException erreur) {
                carte.surligner(List.of());
                signaler("Vérifiez les valeurs numériques saisies.");
            } catch (Exception erreur) {
                carte.surligner(List.of());
                signaler(erreur.getMessage() == null ? "L’opération a échoué." : erreur.getMessage());
            }
        });
        return bouton;
    }

    /** Ajoute un titre et son champ dans un formulaire. */
    private static void champ(JPanel form, String titre, JComponent composant) {
        JLabel label = texte(titre, 14, true);
        label.setLabelFor(composant);
        form.add(label);
        styliserChamp(composant);
        composant.setAlignmentX(Component.LEFT_ALIGNMENT);
        composant.setMinimumSize(new Dimension(0, 33));
        composant.setPreferredSize(new Dimension(composant.getPreferredSize().width, 33));
        composant.setMaximumSize(new Dimension(Integer.MAX_VALUE, 33));
        form.add(composant);
        form.add(Box.createVerticalStrut(6));
    }

    /** Applique la police et le style arrondi à un champ. */
    private static void styliserChamp(JComponent composant) {
        composant.setFont(police(15, false));
        composant.setForeground(ENCRE);
        StyleHiver.champ(composant);
    }

    /** Met deux champs côte à côte sur une même ligne. */
    private static JPanel deuxChamps(String premier, JComponent gauche, String second, JComponent droite) {
        JPanel ligne = transparent(new GridLayout(1, 2, 8, 0));
        ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel colonneGauche = colonne();
        JPanel colonneDroite = colonne();
        champ(colonneGauche, premier, gauche);
        champ(colonneDroite, second, droite);
        ligne.add(colonneGauche);
        ligne.add(colonneDroite);
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, ligne.getPreferredSize().height));
        return ligne;
    }

    /** Crée un texte avec la police de l'interface. */
    private static JLabel texte(String texte, int taille, boolean gras) {
        JLabel label = new JLabel(texte);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setFont(police(taille, gras));
        label.setForeground(ENCRE);
        return label;
    }

    /** Police utilisée partout dans l'interface. */
    private static Font police(int taille, boolean gras) {
        return new Font(Font.SANS_SERIF, gras ? Font.BOLD : Font.PLAIN, taille);
    }

    /** Panneau sans fond avec la disposition donnée. */
    private static JPanel transparent(java.awt.LayoutManager disposition) {
        JPanel panel = new JPanel(disposition);
        panel.setOpaque(false);
        return panel;
    }

    /** Grand panneau blanc arrondi avec une petite ombre. */
    private static JPanel panneau() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(0xD9E7F3));
                g.fillRoundRect(1, 4, getWidth() - 3, getHeight() - 4, 25, 25);
                g.setColor(CARTE);
                g.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 4, 24, 24);
                g.setColor(BORDURE);
                g.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 5, 24, 24);
                g.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 16, 15));
        return panel;
    }

    /** Panneau transparent qui empile ses éléments de haut en bas. */
    private static JPanel colonne() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    /** Panneau de formulaire qui peut défiler. */
    private static JPanel formulaire() {
        JPanel panel = new Formulaire();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createEmptyBorder(9, 8, 7, 8));
        panel.setOpaque(true);
        panel.setBackground(CARTE);
        return panel;
    }

    /** Panneau qui suit la largeur de la zone de défilement (pas de barre horizontale). */
    private static final class Formulaire extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(16, visible.height - 16);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Met le contenu dans une zone qui défile verticalement. */
    private static JScrollPane defilement(JPanel contenu) {
        var scroll = new JScrollPane(contenu, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        StyleHiver.defilement(scroll);
        return scroll;
    }

    /** Action d'un bouton ; elle a le droit de lancer une exception. */
    @FunctionalInterface
    private interface Action {
        void executer() throws Exception;
    }

    /** Un domaine de la liste : son nom et s'il vient du dossier des jeux de test. */
    private record Source(String nom, boolean test) {
        @Override public String toString() { return nom; }
    }

    /** Un élément qu'on peut ouvrir ou fermer : installation (piste/remontée) ou équipement. */
    private record Element(String id, String nom, boolean installation) {
        @Override public String toString() { return id + " · " + nom; }
    }
}