package gui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.border.Border;

final class Theme {
    static final Color FOND = new Color(9, 20, 33);
    static final Color PANNEAU = new Color(15, 32, 49);
    static final Color BORDURE = new Color(39, 62, 82);
    static final Color TEXTE = new Color(234, 245, 251);
    static final Color SECONDAIRE = new Color(157, 184, 203);
    static final Color ACCENT = new Color(99, 231, 211);

    private Theme() { }

    static JLabel texte(String texte, int taille, Color couleur, boolean gras) {
        JLabel label = new JLabel(texte);
        label.setForeground(couleur);
        label.setFont(new Font(Font.SANS_SERIF, gras ? Font.BOLD : Font.PLAIN, taille));
        return label;
    }

    static Border carte(int marge) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(marge, marge, marge, marge));
    }

    static void champ(JComponent composant) {
        composant.setBackground(PANNEAU.brighter());
        composant.setForeground(TEXTE);
    }

    static JButton bouton(String texte, boolean principal) {
        JButton bouton = new JButton(texte);
        bouton.setBackground(principal ? ACCENT : PANNEAU.brighter());
        bouton.setForeground(principal ? FOND : TEXTE);
        bouton.setOpaque(true);
        bouton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        return bouton;
    }
}
