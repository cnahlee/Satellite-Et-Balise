import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

import data.Balise;
import data.Domaine;
import data.Position;
import data.Satellite;
import data.Simulation;
import data.Deplacement.DeplacementStationnaire;
import data.Deplacement.DeplacementVertical;
import demo.ScenarioExemple;
import gui.SimulationAnimation;
import gui.SimulationPanel;

/** Checks the drawing and timer against the actual model instances. */
public final class SimulationCheck {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            checkDirectModel();
            checkConnectionRendering();
            Simulation simulation = ScenarioExemple.creerSimulation();
            for (int i = 0; i < 8; i++) simulation.avancer();
            SimulationPanel panel = new SimulationPanel(simulation);
            panel.setSize(1060, 690);
            try {
                ImageIO.write(render(panel), "png", new File("out/simulation-check.png"));
            } catch (Exception exception) {
                throw new RuntimeException(exception);
            }
            panel.setSize(960, 590);
            render(panel);
            checkBounds(panel);
            SimulationPanel empty = new SimulationPanel(new Simulation(new Domaine(100, 50), List.of(), List.of()));
            empty.setSize(960, 590);
            render(empty);
        });
        checkTimer();
        System.out.println("PASS: direct model positions, strategy changes, range-loss rendering, resize and timer start/pause/resume");
    }

    private static void checkDirectModel() {
        Balise balise = new Balise("REAL-B", new Position(1250, 120), new DeplacementStationnaire(), 10, 4, 20);
        Satellite fixed = new Satellite("REAL-S", new Position(625, 0), 0, 400);
        Simulation simulation = new Simulation(new Domaine(2500, 240), List.of(balise), List.of(fixed));
        SimulationPanel panel = new SimulationPanel(simulation);
        panel.setSize(1060, 690);
        render(panel);
        Point before = panel.getBaliseCenter(balise);
        Point satelliteBefore = panel.getSatelliteCenter(fixed);
        check(before.x == 530, "Panel did not use the model domain width");
        check(before.y == 530, "Panel did not use the model depth scale");
        balise.changerDeplacement(new DeplacementVertical(20));
        simulation.avancer();
        render(panel);
        check(panel.getBaliseCenter(balise).y > before.y, "Real model movement not displayed");
        check(panel.getSatelliteCenter(fixed).equals(satelliteBefore), "Fixed model satellite moved in the view");
        check(simulation.getNumeroPas() == 1, "Drawing changed the simulation");
    }

    private static void checkConnectionRendering() {
        Balise balise = new Balise("B", new Position(50, 0), new DeplacementStationnaire(), 1, 3, 5);
        Satellite satellite = new Satellite("S", new Position(20, 0), 10, 5);
        Simulation simulation = new Simulation(new Domaine(200, 50), List.of(balise), List.of(satellite));
        SimulationPanel panel = new SimulationPanel(simulation);
        panel.setSize(1060, 690);
        for (int i = 0; i < 3; i++) simulation.avancer();
        check(balise.getSatellite() == satellite, "Test did not establish a real connection");
        check(connectionPixels(render(panel)) > 100, "Real connection not drawn");
        simulation.avancer();
        check(balise.getSatellite() == null, "Test did not lose range");
        check(connectionPixels(render(panel)) == 0, "Disconnected model still has a visible connection");
    }

    private static int connectionPixels(BufferedImage image) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0xffffff) == 0x5cf0cd) count++;
            }
        }
        return count;
    }

    private static BufferedImage render(SimulationPanel panel) {
        panel.refresh();
        for (Component child : panel.getComponents()) {
            if (child instanceof Container) ((Container) child).doLayout();
        }
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        return image;
    }

    private static void checkBounds(Container container) {
        for (Component child : container.getComponents()) {
            check(child.getX() >= 0 && child.getY() >= 0
                    && child.getX() + child.getWidth() <= container.getWidth()
                    && child.getY() + child.getHeight() <= container.getHeight(), "Clipped marker");
        }
    }

    private static void checkTimer() throws Exception {
        Simulation simulation = ScenarioExemple.creerSimulation();
        SimulationAnimation[] animation = new SimulationAnimation[1];
        CountDownLatch first = new CountDownLatch(1);
        CountDownLatch resumed = new CountDownLatch(1);
        SwingUtilities.invokeAndWait(() -> {
            animation[0] = new SimulationAnimation(simulation, () -> {
                check(SwingUtilities.isEventDispatchThread(), "Model updated outside Swing thread");
                animation[0].pause();
                if (simulation.getNumeroPas() == 1) first.countDown(); else resumed.countDown();
            });
            animation[0].setSpeed(10);
            check(!animation[0].isRunning(), "Initially running");
            animation[0].start();
        });
        try {
            check(first.await(3, TimeUnit.SECONDS), "Timer did not advance the real model");
            Thread.sleep(250);
            SwingUtilities.invokeAndWait(() -> {
                check(simulation.getNumeroPas() == 1, "Model advanced while paused");
                animation[0].start();
            });
            check(resumed.await(3, TimeUnit.SECONDS), "Timer did not resume");
            SwingUtilities.invokeAndWait(() -> check(simulation.getNumeroPas() == 2, "Resume skipped model steps"));
        } finally {
            SwingUtilities.invokeAndWait(() -> animation[0].pause());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
