package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.AbstractTableModel;
import data.Balise;
import data.EtatBalise;
import data.Instrument;
import data.Mesure;

/** Shows the selected buoy's equipment and the readings currently in its memory. */
final class BaliseInspector extends JPanel {
    private final JComboBox<Balise> choix;
    private final JLabel etat = Theme.texte(" ", 14, Theme.ACCENT, true);
    private final JLabel position = Theme.texte(" ", 12, Theme.SECONDAIRE, false);
    private final JLabel memoire = Theme.texte(" ", 13, Theme.TEXTE, true);
    private final JLabel liaison = Theme.texte(" ", 12, Theme.SECONDAIRE, false);
    private final JProgressBar capacite = new JProgressBar();
    private final JTextArea instruments = new JTextArea(3, 1);
    private final JLabel titreMesures = Theme.texte("Mesures stockées", 13, Theme.ACCENT, true);
    private final MesuresTable donnees = new MesuresTable();
    private Balise baliseAffichee;

    BaliseInspector(List<Balise> balises, Consumer<Balise> selection) {
        super(new BorderLayout(0, 10));
        setBackground(Theme.PANNEAU);
        setBorder(Theme.carte(16));
        setPreferredSize(new Dimension(336, 490));

        choix = new JComboBox<>(balises.toArray(Balise[]::new));
        Theme.champ(choix);
        choix.getAccessibleContext().setAccessibleName("Balise à inspecter");
        choix.setEnabled(!balises.isEmpty());
        DefaultListCellRenderer renduChoix = new DefaultListCellRenderer();
        choix.setRenderer((liste, valeur, index, active, focus) -> {
            JLabel label = (JLabel) renduChoix
                    .getListCellRendererComponent(liste, valeur, index, active, focus);
            label.setText(valeur == null ? "Aucune balise" : valeur.getId());
            label.setBackground(active ? Theme.BORDURE : Theme.PANNEAU);
            label.setForeground(Theme.TEXTE);
            return label;
        });
        choix.addActionListener(event -> {
            actualiser();
            selection.accept(baliseAffichee);
        });

        JPanel resume = new JPanel();
        resume.setOpaque(false);
        resume.setLayout(new BoxLayout(resume, BoxLayout.Y_AXIS));
        ajouter(resume, Theme.texte("Inspecteur de balise", 19, Theme.TEXTE, true), 10);
        ajouter(resume, choix, 10);
        ajouter(resume, etat, 3);
        ajouter(resume, position, 15);
        ajouter(resume, liaison, 8);
        ajouter(resume, memoire, 6);
        capacite.setForeground(Theme.ACCENT);
        capacite.setBackground(Theme.FOND);
        capacite.setBorderPainted(false);
        capacite.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        capacite.getAccessibleContext().setAccessibleName("Occupation de la mémoire");
        ajouter(resume, capacite, 14);
        ajouter(resume, Theme.texte("Équipements", 13, Theme.ACCENT, true), 4);
        instruments.setEditable(false);
        instruments.setLineWrap(true);
        instruments.setWrapStyleWord(true);
        instruments.setMargin(new Insets(3, 5, 3, 5));
        instruments.setBackground(Theme.FOND);
        instruments.setForeground(Theme.TEXTE);
        instruments.getAccessibleContext().setAccessibleName("Équipements de la balise");
        JScrollPane liste = new JScrollPane(instruments);
        liste.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        liste.setMaximumSize(new Dimension(Integer.MAX_VALUE, liste.getPreferredSize().height));
        ajouter(resume, liste, 0);
        add(resume, BorderLayout.NORTH);

        JTable tableau = new JTable(donnees);
        tableau.setRowHeight(26);
        tableau.setFillsViewportHeight(true);
        tableau.setBackground(Theme.FOND);
        tableau.setForeground(Theme.TEXTE);
        tableau.setSelectionBackground(Theme.BORDURE);
        tableau.setSelectionForeground(Theme.TEXTE);
        tableau.setGridColor(Theme.BORDURE);
        tableau.setShowVerticalLines(false);
        tableau.getTableHeader().setBackground(Theme.PANNEAU);
        tableau.getTableHeader().setForeground(Theme.TEXTE);
        tableau.getAccessibleContext().setAccessibleName("Mesures en mémoire, les plus récentes en premier");
        tableau.getColumnModel().getColumn(0).setPreferredWidth(37);
        tableau.getColumnModel().getColumn(1).setPreferredWidth(135);
        tableau.getColumnModel().getColumn(2).setPreferredWidth(85);
        JScrollPane defilement = new JScrollPane(tableau);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        JPanel lectures = new JPanel(new BorderLayout(0, 6));
        lectures.setOpaque(false);
        lectures.add(titreMesures, BorderLayout.NORTH);
        lectures.add(defilement, BorderLayout.CENTER);
        add(lectures, BorderLayout.CENTER);
        actualiser();
        selection.accept(baliseAffichee);
    }

    private static void ajouter(JPanel parent, JComponent enfant, int espace) {
        if (enfant instanceof JLabel) {
            enfant.setMaximumSize(new Dimension(Integer.MAX_VALUE, enfant.getPreferredSize().height));
        }
        enfant.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(enfant);
        if (espace > 0) parent.add(Box.createVerticalStrut(espace));
    }

    void selectionner(Balise balise) { choix.setSelectedItem(balise); }

    void actualiser() {
        Balise selection = (Balise) choix.getSelectedItem();
        if (selection != baliseAffichee || instruments.getText().isEmpty()) {
            baliseAffichee = selection;
            instruments.setText(selection == null || selection.getInstruments().isEmpty() ? "Aucun instrument"
                    : String.join("\n", selection.getInstruments().stream().map(Instrument::libelle).toList()));
            instruments.setCaretPosition(0);
        }
        if (selection == null) {
            etat.setText("Aucune balise à inspecter");
            position.setText(" ");
            memoire.setText("Mémoire");
            return;
        }
        etat.setText(SimulationPanel.nomEtat(selection.getEtat()));
        etat.setForeground(SimulationPanel.stateColor(selection.getEtat()));
        position.setText(String.format("x : %.1f m   ·   Profondeur : %.1f m",
                selection.getPosition().getX(), selection.getPosition().getProfondeur()));
        var stockage = selection.getMemoire();
        actualiserLiaison(selection);
        memoire.setText("Mémoire  " + stockage.getNombreMesures() + " / " + stockage.getCapacite()
                + (stockage.estPleine() ? "  ·  Pleine" : ""));
        capacite.setMaximum(stockage.getCapacite());
        capacite.setValue(stockage.getNombreMesures());
        capacite.setForeground(stockage.estPleine() ? SimulationPanel.stateColor(EtatBalise.REMONTEE) : Theme.ACCENT);
        titreMesures.setText(stockage.getNombreMesures() == 0 ? "Mesures stockées · aucune" : "Mesures stockées");
        donnees.actualiser(stockage.getMesures());
    }

    private void actualiserLiaison(Balise selection) {
        if (selection.getSatellite() != null) {
            liaison.setText(String.format("%s · transmission %d/%d pas", selection.getSatellite().getId(),
                    selection.getPasTransmission(), selection.getDureeTransmission()));
        } else if (selection.getDerniereTransmission() != null) {
            var bilan = selection.getDerniereTransmission();
            liaison.setText(String.format("%d mesure%s → %s · pas %d", bilan.nombreMesures(),
                    bilan.nombreMesures() == 1 ? "" : "s", bilan.satelliteId(), bilan.numeroPas()));
        } else {
            liaison.setText("Aucun transfert effectué");
        }
        liaison.setToolTipText(liaison.getText());
    }

    private static final class MesuresTable extends AbstractTableModel {
        private static final String[] COLONNES = {"Pas", "Instrument", "Lecture"};
        private List<Mesure> mesures = List.of();

        void actualiser(List<Mesure> nouvelles) {
            int ajouts = nouvelles.size() - mesures.size();
            if (nouvelles.equals(mesures)) return;
            boolean ajoutEnTete = ajouts > 0 && nouvelles.subList(0, mesures.size()).equals(mesures);
            mesures = nouvelles;
            if (ajoutEnTete) fireTableRowsInserted(0, ajouts - 1);
            else fireTableDataChanged();
        }

        @Override public int getRowCount() { return mesures.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int colonne) { return COLONNES[colonne]; }

        @Override public Object getValueAt(int ligne, int colonne) {
            Mesure mesure = mesures.get(mesures.size() - 1 - ligne);
            return switch (colonne) {
                case 0 -> mesure.numeroPas();
                case 1 -> mesure.instrumentId();
                default -> String.format("%.2f %s", mesure.valeur(), mesure.unite());
            };
        }
    }
}
