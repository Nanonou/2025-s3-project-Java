// === File: src/fr/iutfbleau/reminder/view/ReminderRenderer.java === //
package fr.iutfbleau.reminder.view;

import fr.iutfbleau.reminder.model.Reminder;

import javax.swing.*;
import java.awt.*;

/**
 * Composant graphique personnalisant l’affichage des rappels
 * dans la liste principale de l’application.
 * Chaque élément affiche un titre et une case à cocher pour indiquer l’état.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 1.2
 */
public class ReminderRenderer extends JPanel implements ListCellRenderer<Reminder> {

    /** Case à cocher affichant l’état du rappel. */
    private final JCheckBox check = new JCheckBox();

    /** Label affichant le titre du rappel. */
    private final JLabel label = new JLabel();

    /** Constructeur : initialise la disposition graphique. */
    public ReminderRenderer() {
        setLayout(new BorderLayout());
        add(label, BorderLayout.CENTER);
        add(check, BorderLayout.EAST);
        setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
    }

    /**
     * Définit le rendu graphique pour chaque cellule de la liste.
     *
     * @param list        liste source
     * @param value       rappel à afficher
     * @param index       index de l’élément
     * @param isSelected  vrai si la cellule est sélectionnée
     * @param cellHasFocus vrai si la cellule a le focus
     * @return le composant prêt à être affiché
     */
    @Override
    public Component getListCellRendererComponent(JList<? extends Reminder> list,
                                                  Reminder value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        String text = "<html>" + (value.isDone() ? "<strike>" : "") +
                escapeHtml(value.getTitle()) +
                (value.isDone() ? "</strike>" : "") + "</html>";
        label.setText(text);

        Color baseBg = value.getTheme().getColor();
        Color fg = Color.BLACK;

        if (value.isDone()) {
            baseBg = new Color(
                    Math.min(baseBg.getRed() + 40, 255),
                    Math.min(baseBg.getGreen() + 40, 255),
                    Math.min(baseBg.getBlue() + 40, 255)
            );
            fg = Color.GRAY;
        }

        setBackground(baseBg);
        label.setForeground(fg);
        check.setSelected(value.isDone());

        if (isSelected)
            setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        else
            setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        return this;
    }

    /** Protège contre l’injection HTML dans les titres. */
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
