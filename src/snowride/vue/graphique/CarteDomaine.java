package snowride.vue.graphique;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.TronconPiste;

/**
 * La carte : dessine le graphe orienté du domaine.
 * Les points sont des cercles, les arcs sont des flèches courbes colorées
 * (couleur de la piste, violet pointillé pour les remontées, gris si fermé).
 * Quand on clique sur un point, la carte prévient l'interface.
 * On peut zoomer avec la molette et déplacer la carte à la souris.
 */
final class CarteDomaine extends JPanel {
    static final Color ENCRE = new Color(0x15344E);
    static final Color VERTE = new Color(0x168052);
    static final Color BLEUE = new Color(0x236DBB);
    static final Color ROUGE = new Color(0xBF3655);
    static final Color NOIRE = new Color(0x262432);
    static final Color REMONTEE = new Color(0x7549AC);
    static final Color FERMEE = new Color(0x777687);
    static final Color HALO = new Color(0xFFD980);
    private static final Color SELECTION = new Color(0x235C91);
    private static final float[] POINTILLES = {8f, 9f};
    // positions fixes (en % de la carte) pour que le domaine d'exemple ait une jolie disposition
    private static final Map<String, Point2D.Double> DISPOSITION_EXEMPLE = Map.of(
            "S", new Point2D.Double(.43, .14), "P", new Point2D.Double(.15, .41),
            "L", new Point2D.Double(.84, .34), "C", new Point2D.Double(.72, .71),
            "V", new Point2D.Double(.30, .81));
    private final Map<Liaison, Rectangle> etiquettes = new LinkedHashMap<>();
    private List<Point> points = List.of();
    private List<Liaison> liaisons = List.of();
    private Set<String> trajet = Set.of();
    private String depart;
    private String arrivee;
    private String pointSurvole;
    private double zoom = 1;
    private double decalageX;
    private double decalageY;

    /** Crée la carte ; selection est appelé avec le point cliqué. */
    CarteDomaine(Consumer<Point> selection) {
        setPreferredSize(new Dimension(560, 480));
        setToolTipText("Cliquez sur un point ou zoomez avec la molette.");
        getAccessibleContext().setAccessibleName("Carte schématique des pistes et remontées");
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // gestion de la souris : clic sur un point, glisser pour déplacer, survol
        MouseAdapter souris = new MouseAdapter() {
            private java.awt.Point ancrage;

            @Override
            public void mouseClicked(MouseEvent e) {
                Point point = pointSous(e);
                if (point != null && SwingUtilities.isLeftMouseButton(e)) {
                    selection.accept(point);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) ancrage = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (ancrage == null) return;
                decalageX += e.getX() - ancrage.x;
                decalageY += e.getY() - ancrage.y;
                bornerDecalage();
                ancrage = e.getPoint();
                pointSurvole = null;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                ancrage = null;
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                Point point = pointSous(e);
                pointSurvole = point == null ? null : point.getId();
                setCursor(Cursor.getPredefinedCursor(point != null ? Cursor.HAND_CURSOR : Cursor.MOVE_CURSOR));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                pointSurvole = null;
                repaint();
            }
        };
        addMouseListener(souris);
        addMouseMotionListener(souris);
        addMouseWheelListener(e -> ajusterZoom(Math.pow(1.25, -e.getPreciseWheelRotation()), e.getX(), e.getY()));
    }

    /** Affiche un nouveau domaine (points et liaisons) et remet le zoom à zéro. */
    void charger(Collection<Point> points, Collection<Liaison> liaisons) {
        this.points = List.copyOf(points);
        this.liaisons = List.copyOf(liaisons);
        trajet = Set.of();
        recentrer();
    }

    /** Zoom depuis le centre de la carte (boutons + et -). */
    void zoomer(double facteur) {
        ajusterZoom(facteur, getWidth() / 2.0, getHeight() / 2.0);
    }

    /** Revient au zoom normal, carte centrée. */
    void recentrer() {
        double avant = zoom;
        zoom = 1;
        decalageX = 0;
        decalageY = 0;
        firePropertyChange("zoom", avant, zoom);
        repaint();
    }

    /** Change le zoom (entre 1 et 3) en gardant fixe le point sous la souris. */
    private void ajusterZoom(double facteur, double x, double y) {
        double avant = zoom;
        double apres = Math.max(1.0, Math.min(3.0, avant * facteur));
        if (avant == apres) return;
        double ratio = apres / avant;
        decalageX = ratio * decalageX + (1 - ratio) * (x - getWidth() / 2.0);
        decalageY = ratio * decalageY + (1 - ratio) * (y - getHeight() / 2.0);
        zoom = apres;
        bornerDecalage();
        firePropertyChange("zoom", avant, zoom);
        repaint();
    }

    /** Empêche de faire sortir la carte de l'écran en la déplaçant. */
    private void bornerDecalage() {
        double limiteX = (zoom - 1) * getWidth() / 2.0;
        double limiteY = (zoom - 1) * getHeight() / 2.0;
        decalageX = Math.max(-limiteX, Math.min(limiteX, decalageX));
        decalageY = Math.max(-limiteY, Math.min(limiteY, decalageY));
    }

    /** Met en évidence les liaisons du trajet trouvé. */
    void surligner(Collection<Liaison> etapes) {
        trajet = etapes.stream().map(Liaison::getId).collect(Collectors.toSet());
        repaint();
    }

    /** Colorie les points de départ et d'arrivée choisis. */
    void marquer(String depart, String arrivee) {
        this.depart = depart;
        this.arrivee = arrivee;
        repaint();
    }

    @Override
    /** Texte de l'info-bulle : infos du point ou de la liaison sous la souris. */
    public String getToolTipText(MouseEvent e) {
        Point point = pointSous(e);
        if (point != null) return point.getNom() + " · " + point.getAltitude() + " m";
        for (var etiquette : etiquettes.entrySet()) {
            if (etiquette.getValue().contains(e.getPoint())) {
                Liaison liaison = etiquette.getKey();
                return String.format("%s · %s · %.0f min · %d m%s", liaison.getNom(), liaison.getDescriptionType(),
                        liaison.getDuree(), liaison.getLongueur(), liaison.estOuverte() ? "" : " · fermée");
            }
        }
        return "Molette pour zoomer, glisser pour déplacer la carte.";
    }

    /** Le point sous la souris, ou null s'il n'y en a pas. */
    private Point pointSous(MouseEvent e) {
        Map<String, Point2D.Double> positions = positions();
        return points.stream().filter(p -> positions.get(p.getId()).distance(e.getPoint()) <= 22)
                .findFirst().orElse(null);
    }

    /**
     * Calcule où dessiner chaque point à l'écran.
     * Pour le domaine d'exemple on prend les positions fixes, sinon on range
     * les points en grille, les plus bas en bas. Ensuite on applique le zoom.
     */
    private Map<String, Point2D.Double> positions() {
        Map<String, Point2D.Double> positions = new LinkedHashMap<>();
        boolean exemple = points.size() == DISPOSITION_EXEMPLE.size()
                && points.stream().allMatch(p -> DISPOSITION_EXEMPLE.containsKey(p.getId()));
        var ordonnes = points.stream().sorted(Comparator.comparingInt(Point::getAltitude)
                .thenComparing(Point::getId)).toList();
        if (exemple) {
            for (Point point : ordonnes) {
                Point2D.Double pos = DISPOSITION_EXEMPLE.get(point.getId());
                positions.put(point.getId(), new Point2D.Double(pos.x * getWidth(), pos.y * getHeight()));
            }
        } else {
            int colonnes = Math.max(1, (int) Math.ceil(Math.sqrt(ordonnes.size())));
            int lignes = (ordonnes.size() + colonnes - 1) / colonnes;
            for (int i = 0; i < ordonnes.size(); i++) {
                int ligne = i / colonnes;
                double x = getWidth() * (0.13 + .74 * ((i % colonnes + .5) / colonnes));
                double y = getHeight() * (.82 - .68 * ((ligne + .5) / lignes));
                positions.put(ordonnes.get(i).getId(), new Point2D.Double(x, y));
            }
        }
        bornerDecalage();
        for (var position : positions.values()) {
            position.x = (position.x - getWidth() / 2.0) * zoom + getWidth() / 2.0 + decalageX;
            position.y = (position.y - getHeight() / 2.0) * zoom + getHeight() / 2.0 + decalageY;
        }
        return positions;
    }

    @Override
    /**
     * Dessine toute la carte : le décor, puis les arcs, puis les points.
     * Les arcs entre deux mêmes points sont écartés pour ne pas se superposer
     * (multigraphe), et ceux du trajet sont dessinés en dernier pour être au-dessus.
     */
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            dessinerRelief(g);
            etiquettes.clear();

            Map<String, Point2D.Double> positions = positions();
            Map<List<String>, List<Liaison>> groupes = new LinkedHashMap<>();
            for (Liaison liaison : liaisons) {
                List<String> paire = List.of(liaison.getDepart().getId(), liaison.getArrivee().getId());
                if (paire.get(0).compareTo(paire.get(1)) > 0) {
                    paire = List.of(paire.get(1), paire.get(0));
                }
                groupes.computeIfAbsent(paire, cle -> new ArrayList<>()).add(liaison);
            }
            for (boolean visible : new boolean[]{false, true}) {
                for (var entree : groupes.entrySet()) {
                    List<Liaison> groupe = entree.getValue();
                    for (int i = 0; i < groupe.size(); i++) {
                        Liaison arc = groupe.get(i);
                        if (trajet.contains(arc.getId()) == visible) {
                            double ecart = (i - (groupe.size() - 1) / 2.0) * Math.min(64, 170.0 / groupe.size());
                            if (!arc.getDepart().getId().equals(entree.getKey().get(0))) {
                                ecart = -ecart;
                            }
                            dessinerArc(g, arc, positions, ecart, visible);
                        }
                    }
                }
            }
            for (Point point : points) {
                dessinerPoint(g, point, positions.get(point.getId()));
            }
        } finally {
            g.dispose();
        }
    }

    /** Dessine le décor de fond : ciel, montagnes, sapins et flocons. */
    private void dessinerRelief(Graphics2D g) {
        int largeur = getWidth(), hauteur = getHeight();
        g.setPaint(new GradientPaint(0, 0, new Color(0xCFE6FB), largeur, hauteur, new Color(0xF9F9FF)));
        g.fillRect(0, 0, largeur, hauteur);
        g.setColor(new Color(0xB9FFFFFF, true));
        g.fill(new Ellipse2D.Double(largeur * .79, hauteur * .05, hauteur * .19, hauteur * .19));

        Graphics2D relief = (Graphics2D) g.create();
        relief.scale(largeur, hauteur);
        surface(relief, 0xC0D7F2, 0,.39, .16,.17, .27,.36, .44,.29, .63,.11, .77,.32,
                .90,.16, 1,.33, 1,1, 0,1);
        surface(relief, 0xE2E9F9, 0,.48, .16,.17, .11,.36, .20,.33, .27,.36, .43,.59, 0,.75);
        surface(relief, 0xF1F7FF, .44,.29, .63,.11, .77,.32, .69,.27, .65,.30, .60,.24, .54,.30);
        surface(relief, 0xF4F7FF, .77,.32, .90,.16, 1,.33, .92,.27, .88,.30, .86,.25);
        surface(relief, 0xE8F3FD, 0,.57, .15,.49, .35,.69, .58,.53, .78,.60, 1,.46, 1,1, 0,1);
        surface(relief, 0xF5FAFF, 0,.77, .23,.69, .46,.81, .71,.74, 1,.76, 1,1, 0,1);
        relief.dispose();

        g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < 5; i++) {
            double y = hauteur * (.56 + .104 * i);
            Path2D ligne = new Path2D.Double();
            ligne.moveTo(-20, y);
            ligne.curveTo(largeur * .23, y - hauteur * .18, largeur * .47, y + hauteur * .14,
                    largeur * .68, y + hauteur * .03);
            ligne.curveTo(largeur * .81, y - hauteur * .09, largeur * .94, y - hauteur * .11, largeur + 20, y);
            g.setColor(new Color(0x5FA7C6E1, true));
            g.draw(ligne);
        }
        for (double[] arbre : new double[][]{
                {.045,.71,.60}, {.075,.75,.73}, {.11,.73,.52}, {.13,.78,.85},
                {.87,.77,.55}, {.91,.80,.85}, {.95,.77,.65}, {.97,.84,.83},
                {.83,.90,.45}, {.89,.93,.60}}) {
            dessinerSapin(g, arbre[0] * largeur, arbre[1] * hauteur, arbre[2] * hauteur / 18);
        }
        for (double[] point : new double[][]{{.06,.17,7},{.08,.45,5},{.18,.09,6},{.30,.08,4},
                {.62,.11,6},{.89,.12,8},{.95,.36,6},{.95,.60,8},{.07,.86,6},{.24,.93,6},{.75,.93,8}}) {
            StyleHiver.flocon(g, point[0] * largeur, point[1] * hauteur, point[2],
                    new Color(0xCF76A9CC, true));
        }
        g.setColor(new Color(0xDAFFFFFF, true));
        for (int i = 0; i < 53; i++) {
            int x = (int) (largeur * ((i * 163 % 503) / 503.0));
            int y = (int) (hauteur * ((i * 111 % 347) / 347.0));
            int diametre = 2 + i % 4;
            g.fillOval(x, y, diametre, diametre);
        }
    }

    /** Dessine un petit sapin enneigé. */
    private static void dessinerSapin(Graphics2D g, double x, double y, double h) {
        g.setColor(new Color(0x669ABACD, true));
        g.fill(new Ellipse2D.Double(x - h * .38, y - h * .10, h, h * .20));
        g.setColor(new Color(0x7EA4BA));
        g.fill(new java.awt.geom.Rectangle2D.Double(x - h * .05, y - h * .17, h * .10, h * .17));
        Path2D silhouette = new Path2D.Double();
        silhouette.moveTo(x, y - h);
        silhouette.lineTo(x + h * .20, y - h * .56);
        silhouette.lineTo(x + h * .13, y - h * .56);
        silhouette.lineTo(x + h * .32, y - h * .15);
        silhouette.lineTo(x - h * .32, y - h * .15);
        silhouette.lineTo(x - h * .13, y - h * .56);
        silhouette.lineTo(x - h * .20, y - h * .56);
        silhouette.closePath();
        g.setColor(new Color(0x7EA6BD));
        g.fill(silhouette);
        Path2D neige = new Path2D.Double();
        neige.moveTo(x, y - h);
        neige.lineTo(x + h * .13, y - h * .70);
        neige.lineTo(x + h * .04, y - h * .74);
        neige.lineTo(x - h * .12, y - h * .71);
        neige.closePath();
        g.setColor(new Color(0xF5FBFF));
        g.fill(neige);
    }

    /** Remplit une forme donnée par une liste de coordonnées (x1, y1, x2, y2...). */
    private static void surface(Graphics2D g, int couleur, double... coordonnees) {
        Path2D forme = new Path2D.Double();
        forme.moveTo(coordonnees[0], coordonnees[1]);
        for (int i = 2; i < coordonnees.length; i += 2) {
            forme.lineTo(coordonnees[i], coordonnees[i + 1]);
        }
        forme.closePath();
        g.setColor(new Color(couleur));
        g.fill(forme);
    }

    /**
     * Dessine une liaison en courbe avec une flèche dans le sens du parcours
     * et une étiquette avec son identifiant. Pointillés pour une remontée ou une liaison fermée.
     */
    private void dessinerArc(Graphics2D g, Liaison arc, Map<String, Point2D.Double> positions,
                             double ecart, boolean selectionne) {
        var a = positions.get(arc.getDepart().getId());
        var b = positions.get(arc.getArrivee().getId());
        double dx = b.x - a.x, dy = b.y - a.y;
        double longueur = Math.hypot(dx, dy);
        if (longueur == 0) return;
        double cx = (a.x + b.x) / 2 - ecart * dy / longueur;
        double cy = (a.y + b.y) / 2 + ecart * dx / longueur;
        var courbe = new QuadCurve2D.Double(a.x, a.y, cx, cy, b.x, b.y);
        g.setColor(selectionne ? HALO : new Color(0xFFFDFEFF, true));
        g.setStroke(new BasicStroke(selectionne ? 16 : 9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(courbe);
        Color couleur = couleur(arc);
        g.setColor(couleur);
        float largeur = selectionne ? 7 : 4.5f;
        g.setStroke(new BasicStroke(largeur, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                10, arc instanceof Remontee || !arc.estOuverte() ? POINTILLES : null, 0));
        g.draw(courbe);

        double t = .69, u = 1 - t;
        double x = u * u * a.x + 2 * u * t * cx + t * t * b.x;
        double y = u * u * a.y + 2 * u * t * cy + t * t * b.y;
        double angle = Math.atan2(u * (cy - a.y) + t * (b.y - cy), u * (cx - a.x) + t * (b.x - cx));
        Path2D fleche = new Path2D.Double();
        fleche.moveTo(x, y);
        fleche.lineTo(x - 14 * Math.cos(angle - .48), y - 14 * Math.sin(angle - .48));
        fleche.lineTo(x - 14 * Math.cos(angle + .48), y - 14 * Math.sin(angle + .48));
        fleche.closePath();
        g.fill(fleche);
        if (liaisons.size() <= 18) {
            int labelX = (int) (.25 * a.x + .50 * cx + .25 * b.x);
            int labelY = (int) (.25 * a.y + .50 * cy + .25 * b.y);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            String id = arc.getId();
            int taille = g.getFontMetrics().stringWidth(id);
            g.setColor(couleur);
            Rectangle badge = new Rectangle(labelX - taille / 2 - 7, labelY - 11, taille + 14, 22);
            etiquettes.put(arc, badge);
            g.fillRoundRect(badge.x, badge.y, badge.width, badge.height, 12, 12);
            g.setColor(Color.WHITE);
            g.drawString(id, labelX - taille / 2, labelY + 5);
        }
    }

    /** Couleur d'une liaison : gris si fermée, couleur du niveau pour une piste, violet pour une remontée. */
    static Color couleur(Liaison arc) {
        if (!arc.estOuverte()) return FERMEE;
        if (arc instanceof TronconPiste piste) {
            return switch (piste.getNiveau()) {
                case VERTE -> VERTE;
                case BLEUE -> BLEUE;
                case ROUGE -> ROUGE;
                case NOIRE -> NOIRE;
            };
        }
        return REMONTEE;
    }

    /** Dessine un point (cercle avec son identifiant) et son nom en dessous. */
    private void dessinerPoint(Graphics2D g, Point point, Point2D.Double centre) {
        boolean selectionne = point.getId().equals(depart) || point.getId().equals(arrivee);
        if (centre.x < -18 || centre.x > getWidth() + 18 || centre.y < -18 || centre.y > getHeight() + 18) {
            return;
        }
        if (point.getId().equals(pointSurvole)) {
            g.setColor(new Color(0xBBDCF7));
            g.fill(new Ellipse2D.Double(centre.x - 21, centre.y - 21, 42, 42));
        }
        var cercle = new Ellipse2D.Double(centre.x - 19, centre.y - 19, 38, 38);
        g.setColor(selectionne ? SELECTION : Color.WHITE);
        g.fill(cercle);
        g.setStroke(new BasicStroke(2.4f));
        g.setColor(SELECTION);
        g.draw(cercle);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.setColor(selectionne ? Color.WHITE : ENCRE);
        String id = point.getId();
        g.drawString(id, (float) centre.x - g.getFontMetrics().stringWidth(id) / 2f, (float) centre.y + 6);
        if (points.size() <= 20) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
            String nom = point.getNom() + " · " + point.getAltitude() + " m";
            int largeur = g.getFontMetrics().stringWidth(nom);
            int x = Math.max(6, Math.min((int) centre.x - largeur / 2, getWidth() - largeur - 6));
            int y = (int) centre.y + 39;
            g.setColor(new Color(0xF8FCFF));
            g.fillRoundRect(x - 5, y - 16, largeur + 10, 22, 10, 10);
            g.setColor(ENCRE);
            g.drawString(nom, x, y);
        }
    }
}