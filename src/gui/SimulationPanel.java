package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

import Nicellipse.src.nicellipse.component.NiEllipse;
import Nicellipse.src.nicellipse.component.NiSpace;
import data.Balise;
import data.EtatBalise;
import data.Position;
import data.Satellite;
import data.Simulation;

/** Draws the model objects directly. Only pixel coordinates and colours belong here. */
public final class SimulationPanel extends NiSpace {
    private static final long serialVersionUID = 1L;
    private static final Color AVAILABLE = new Color(92, 225, 166);
    private static final Color BUSY = new Color(255, 190, 92);
    private static final Color LINK = new Color(92, 240, 205);
    private final Simulation simulation;
    private final Map<Satellite, NiEllipse> satellites = new LinkedHashMap<>();
    private final Map<Balise, NiEllipse> balises = new LinkedHashMap<>();
    private Balise selection;
    private Consumer<Balise> onSelection = balise -> { };

    public SimulationPanel(Simulation simulation) {
        super("Satellites et balises", new Dimension(1060, 690));
        this.simulation = simulation;
        setBackground(Theme.FOND);
        // The model's entity lists are fixed for the lifetime of a simulation.
        for (Satellite satellite : simulation.getSatellites()) satellites.put(satellite, addMarker());
        for (Balise balise : simulation.getBalises()) {
            NiEllipse marker = addMarker();
            marker.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            marker.setToolTipText("Inspecter " + balise.getId());
            marker.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent event) {
                    onSelection.accept(balise);
                }
            });
            balises.put(balise, marker);
        }
    }

    void onSelection(Consumer<Balise> action) { onSelection = action; }

    void selectionner(Balise balise) {
        selection = balise;
        repaint();
    }

    private NiEllipse addMarker() {
        NiEllipse marker = new NiEllipse();
        marker.setBorderColor(Color.WHITE);
        add(marker);
        return marker;
    }

    public void refresh() {
        doLayout();
        repaint();
    }

    private int orbitalHeight() { return (int) (getHeight() * 0.56); }
    private int surfaceY() { return orbitalHeight() + 48; }
    private int waterHeight() { return Math.max(0, getHeight() - surfaceY() - 65); }
    private double radiusY() { return Math.max(0, Math.min(getWidth() / 2.0 - 120, orbitalHeight() / 2.0 - 45)); }
    private double radiusX() { return Math.min(radiusY() * 1.8, Math.max(0, getWidth() / 2.0 - 120)); }

    private double orbitScale(Satellite satellite) {
        int index = simulation.getSatellites().indexOf(satellite);
        return 0.5 + 0.5 * index / Math.max(1, simulation.getSatellites().size() - 1);
    }

    /** Schematic orbit: one circuit of the model's horizontal domain is one revolution. */
    public Point getSatelliteCenter(Satellite satellite) {
        double angle = 2 * Math.PI * satellite.getPosition().getX() / simulation.getDomaine().getLargeur();
        double scale = orbitScale(satellite);
        return new Point(getWidth() / 2 + (int) Math.round(radiusX() * scale * Math.cos(angle)),
                orbitalHeight() / 2 - (int) Math.round(radiusY() * scale * Math.sin(angle)));
    }

    public Point getBaliseCenter(Balise balise) {
        Position position = balise.getPosition();
        int x = 65 + (int) Math.round(position.getX() / simulation.getDomaine().getLargeur()
                * Math.max(0, getWidth() - 130));
        int y = surfaceY() + (int) Math.round(position.getProfondeur()
                / simulation.getDomaine().getProfondeurMax() * waterHeight());
        return new Point(x, y);
    }

    @Override
    public void doLayout() {
        for (Map.Entry<Satellite, NiEllipse> entry : satellites.entrySet()) {
            Point point = getSatelliteCenter(entry.getKey());
            entry.getValue().setBounds(point.x - 8, point.y - 8, 16, 16);
            entry.getValue().setBackground(entry.getKey().estDisponible() ? AVAILABLE : BUSY);
        }
        for (Map.Entry<Balise, NiEllipse> entry : balises.entrySet()) {
            Point point = getBaliseCenter(entry.getKey());
            entry.getValue().setBounds(point.x - 8, point.y - 8, 16, 16);
            entry.getValue().setBackground(stateColor(entry.getKey().getEtat()));
        }
    }

    static Color stateColor(EtatBalise state) {
        switch (state) {
            case REMONTEE: return BUSY;
            case ATTENTE: return new Color(213, 180, 255);
            case TRANSMISSION: return LINK;
            default: return new Color(129, 204, 255);
        }
    }

    static String nomEtat(EtatBalise etat) {
        return switch (etat) {
            case COLLECTE -> "Collecte";
            case REMONTEE -> "Remontée";
            case ATTENTE -> "En attente";
            case TRANSMISSION -> "Transmission";
        };
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawBackground(g);
        drawConnections(g);
        if (selection != null) {
            Point point = getBaliseCenter(selection);
            g.setColor(new Color(206, 245, 255, 75));
            g.fillOval(point.x - 15, point.y - 15, 30, 30);
            g.setColor(Theme.TEXTE);
            g.drawOval(point.x - 13, point.y - 13, 26, 26);
        }
        drawLabels(g);
        g.dispose();
    }

    private void drawBackground(Graphics2D g) {
        int orbital = orbitalHeight();
        g.setPaint(new GradientPaint(0, 0, new Color(9, 17, 33), 0, Math.max(1, orbital), new Color(17, 43, 64)));
        g.fillRect(0, 0, getWidth(), orbital);
        Random stars = new Random(17);
        for (int i = 0; i < 145; i++) {
            int x = (int) (stars.nextDouble() * getWidth());
            int y = (int) (stars.nextDouble() * orbital);
            int size = i % 12 == 0 ? 2 : 1;
            g.setColor(new Color(183, 213, 244, 45 + stars.nextInt(105)));
            g.fillOval(x, y, size, size);
        }
        g.setColor(new Color(73, 110, 142));
        for (Satellite satellite : simulation.getSatellites()) {
            double rx = radiusX() * orbitScale(satellite);
            double ry = radiusY() * orbitScale(satellite);
            g.draw(new Ellipse2D.Double(getWidth() / 2.0 - rx, orbitalHeight() / 2.0 - ry, rx * 2, ry * 2));
        }
        dessinerTerre(g);
        g.setPaint(new GradientPaint(0, orbital, new Color(17, 66, 87), 0, Math.max(orbital + 1, getHeight()),
                new Color(6, 25, 45)));
        g.fillRect(0, orbital, getWidth(), getHeight() - orbital);
        g.setColor(new Color(77, 132, 159));
        g.drawLine(0, orbital, getWidth(), orbital);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        for (int tick = 0; tick <= 4; tick++) {
            int y = surfaceY() + waterHeight() * tick / 4;
            g.setColor(tick == 0 ? new Color(104, 200, 227) : new Color(33, 75, 95));
            g.drawLine(52, y, getWidth() - 12, y);
            g.setColor(new Color(164, 196, 215));
            g.drawString(Math.round(simulation.getDomaine().getProfondeurMax() * tick / 4) + " m", 8, y + 4);
        }
        g.setFont(g.getFont().deriveFont(Font.BOLD, 13f));
        g.setColor(Theme.TEXTE);
        g.drawString("Orbites schématiques", 18, 25);
        g.drawString("Coupe de l’océan", 18, orbital + 25);
        g.setFont(g.getFont().deriveFont(Font.PLAIN, 12f));
        g.setColor(Theme.SECONDAIRE);
        String largeur = "0 à " + Math.round(simulation.getDomaine().getLargeur()) + " m";
        g.drawString(largeur, getWidth() - g.getFontMetrics().stringWidth(largeur) - 18, orbital + 25);
        g.drawString("Pointillés : liaison active", 18, getHeight() - 13);
    }

    private void dessinerTerre(Graphics2D g) {
        double rayon = radiusY() * 0.31;
        if (rayon < 2) return;
        double x = getWidth() / 2.0;
        double y = orbitalHeight() / 2.0;
        Ellipse2D globe = new Ellipse2D.Double(x - rayon, y - rayon, 2 * rayon, 2 * rayon);
        g.setColor(new Color(79, 181, 239, 45));
        g.fill(new Ellipse2D.Double(x - rayon - 5, y - rayon - 5, 2 * rayon + 10, 2 * rayon + 10));
        g.setPaint(new RadialGradientPaint((float) (x - rayon / 3), (float) (y - rayon / 3),
                (float) (rayon * 1.5), new float[] {0, 1},
                new Color[] {new Color(50, 151, 185), new Color(13, 48, 101)}));
        g.fill(globe);
        g.setColor(new Color(153, 222, 243, 145));
        g.draw(globe);
        g.draw(new Ellipse2D.Double(x - rayon / 2, y - rayon, rayon, 2 * rayon));
        g.draw(new Ellipse2D.Double(x - rayon, y - rayon / 2, 2 * rayon, rayon));
    }

    private void drawConnections(Graphics2D g) {
        g.setColor(LINK);
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                10, new float[] {8, 6}, 0));
        for (Balise balise : simulation.getBalises()) {
            Satellite satellite = balise.getSatellite();
            if (satellite != null) {
                Point from = getBaliseCenter(balise);
                Point to = getSatelliteCenter(satellite);
                g.drawLine(from.x, from.y, to.x, to.y);
            }
        }
        g.setStroke(new BasicStroke(1));
    }

    private void drawLabels(Graphics2D g) {
        List<Rectangle> occupied = new ArrayList<>();
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        int margeTerre = (int) Math.ceil(radiusY() * 0.31) + 8;
        occupied.add(new Rectangle(getWidth() / 2 - margeTerre, orbitalHeight() / 2 - margeTerre,
                2 * margeTerre, 2 * margeTerre));
        for (NiEllipse marker : satellites.values()) occupied.add(marker.getBounds());
        for (Satellite satellite : simulation.getSatellites()) {
            String text = satellite.getId() + " · " + (satellite.estDisponible() ? "Disponible" : "Occupé");
            Rectangle bounds = labelBounds(g, text, getSatelliteCenter(satellite));
            while (overlaps(bounds, occupied) && bounds.y + 2 * bounds.height < orbitalHeight()) {
                bounds.y += bounds.height + 4;
            }
            occupied.add(bounds);
            dessinerEtiquette(g, text, bounds, satellite.estDisponible() ? AVAILABLE : BUSY);
        }
        for (NiEllipse marker : balises.values()) occupied.add(marker.getBounds());
        for (Balise balise : simulation.getBalises()) {
            Point center = getBaliseCenter(balise);
            String text = balise.getId() + " · " + nomEtat(balise.getEtat());
            Rectangle bounds = labelBounds(g, text, center);
            while (overlaps(bounds, occupied) && bounds.y + 2 * bounds.height < getHeight() - 23) {
                bounds.y += bounds.height + 5;
            }
            occupied.add(bounds);
            dessinerEtiquette(g, text, bounds, stateColor(balise.getEtat()));
        }
    }

    private void dessinerEtiquette(Graphics2D g, String texte, Rectangle position, Color couleur) {
        g.setColor(new Color(8, 24, 39, 222));
        g.fillRoundRect(position.x - 5, position.y - 2, position.width + 10, position.height + 4, 9, 9);
        g.setColor(couleur);
        g.drawString(texte, position.x, position.y + g.getFontMetrics().getAscent());
    }

    private Rectangle labelBounds(Graphics2D g, String text, Point center) {
        int width = g.getFontMetrics().stringWidth(text);
        int x = Math.max(7, Math.min(center.x - width / 2, getWidth() - width - 7));
        return new Rectangle(x, center.y + 16, width, g.getFontMetrics().getHeight());
    }

    private boolean overlaps(Rectangle bounds, List<Rectangle> occupied) {
        for (Rectangle rectangle : occupied) {
            if (rectangle.intersects(bounds)) return true;
        }
        return false;
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        super.paintChildren(g);
        g.dispose();
    }
}
