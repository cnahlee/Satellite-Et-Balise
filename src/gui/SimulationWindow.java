package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import data.Simulation;

/** The window, scene, inspector and timer all use the same simulation model. */
public final class SimulationWindow extends JFrame {
    private static final long serialVersionUID = 1L;
    private final Simulation simulation;
    private final SimulationPanel scene;
    private final BaliseInspector inspecteur;
    private final SimulationAnimation animation;
    private final JButton startButton = Theme.bouton("Démarrer", true);
    private final JButton pauseButton = Theme.bouton("Pause", false);
    private final JButton stepButton = Theme.bouton("Pas suivant", false);
    private final JLabel simulationTime = Theme.texte("", 14, Theme.ACCENT, true);

    public SimulationWindow(Simulation simulation) {
        super("Satellites et balises");
        this.simulation = simulation;
        scene = new SimulationPanel(simulation);
        scene.setPreferredSize(new Dimension(790, 560));
        inspecteur = new BaliseInspector(simulation.getBalises(), scene::selectionner);
        scene.onSelection(inspecteur::selectionner);
        animation = new SimulationAnimation(simulation, this::refresh);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel contenu = new JPanel(new BorderLayout(0, 12));
        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setContentPane(contenu);

        JPanel entete = new JPanel(new BorderLayout(8, 3));
        entete.setOpaque(false);
        entete.add(Theme.texte("Satellites et balises", 28, Theme.TEXTE, true), BorderLayout.NORTH);
        entete.add(Theme.texte(simulation.getSatellites().size() + " satellite(s)  ·  "
                + simulation.getBalises().size() + " balise(s)", 13, Theme.SECONDAIRE, false), BorderLayout.WEST);
        entete.add(simulationTime, BorderLayout.EAST);
        contenu.add(entete, BorderLayout.NORTH);

        JPanel mission = new JPanel(new BorderLayout(12, 0));
        mission.setOpaque(false);
        scene.setBorder(Theme.carte(0));
        mission.add(scene, BorderLayout.CENTER);
        mission.add(inspecteur, BorderLayout.EAST);
        contenu.add(mission, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        controls.setBackground(Theme.PANNEAU);
        controls.setBorder(Theme.carte(8));
        controls.add(startButton);
        controls.add(pauseButton);
        controls.add(stepButton);
        JLabel vitesse = Theme.texte("Vitesse", 13, Theme.SECONDAIRE, true);
        controls.add(vitesse);
        JComboBox<Integer> speed = new JComboBox<>(new Integer[] {1, 2, 5, 10});
        vitesse.setLabelFor(speed);
        Theme.champ(speed);
        speed.setToolTipText("Nombre de pas simulés par seconde réelle");
        speed.addActionListener(event -> animation.setSpeed((Integer) speed.getSelectedItem()));
        controls.add(speed);
        controls.add(Theme.texte("pas/s", 12, Theme.SECONDAIRE, false));
        contenu.add(controls, BorderLayout.SOUTH);

        startButton.addActionListener(event -> {
            animation.start();
            refresh();
        });
        pauseButton.addActionListener(event -> {
            animation.pause();
            refresh();
        });
        stepButton.addActionListener(event -> animation.step());
        refresh();
        setMinimumSize(new Dimension(990, 650));
        pack();
        setLocationRelativeTo(null);
    }

    private void refresh() {
        scene.refresh();
        inspecteur.actualiser();
        boolean running = animation.isRunning();
        startButton.setEnabled(!running);
        pauseButton.setEnabled(running);
        stepButton.setEnabled(!running);
        simulationTime.setText((running ? "En cours" : "En pause")
                + "   ·   Pas " + simulation.getNumeroPas() + "   ·   " + simulation.getNumeroPas() + " s");
    }

    @Override
    public void dispose() {
        animation.pause();
        super.dispose();
    }
}
