// === File: src/fr/iutfbleau/reminder/model/Theme.java === //
package fr.iutfbleau.reminder.model;

import java.awt.Color;

/**
 * Enumération représentant les différents thèmes de couleur disponibles
 * pour un rappel dans StickyReminders.
 * Chaque thème correspond à une couleur d’arrière-plan.
 *
 * @author Clément Laporte
 * @version 1.5
 */
public enum Theme {

    /** Thème orange. */
    ORANGE(new Color(255, 209, 179)),

    /** Thème vert. */
    VERT(new Color(180, 248, 200)),

    /** Thème bleu. */
    BLEU(new Color(160, 216, 241)),

    /** Thème violet. */
    VIOLET(new Color(180, 160, 255)),

    /** Thème jaune. */
    JAUNE(new Color(255, 242, 160)),

    /** Thème rose. */
    ROSE(new Color(255, 181, 232)),

    /** Thème rouge. */
    ROUGE(new Color(255, 153, 153));

    /** Couleur associée au thème. */
    private final Color color;

    /**
     * Constructeur privé de l'énumération.
     *
     * @param c couleur associée
     */
    Theme(Color c) { this.color = c; }

    /**
     * Retourne la couleur associée au thème.
     *
     * @return couleur du thème
     */
    public Color getColor() { return color; }
}
