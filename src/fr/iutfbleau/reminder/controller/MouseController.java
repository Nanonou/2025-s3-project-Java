// === File: src/fr/iutfbleau/reminder/controller/MouseController.java === //
package fr.iutfbleau.reminder.controller;

import fr.iutfbleau.reminder.model.Reminder;
import fr.iutfbleau.reminder.view.MainWindow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Contrôleur de souris associé à la liste des rappels.
 * - Clic sur la case à cocher OU clic avec la molette de la souris sur le rappel: marque ou démarque un rappel.
 * - Double-clic : ouvre la vue du rappel.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 1.2
 */
public class MouseController extends MouseAdapter {

    private final MainController controller;

    /**
     * @param controller référence au contrôleur principal
     */
    public MouseController(MainController controller) {
        this.controller = controller;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        MainWindow view = (MainWindow) SwingUtilities.getWindowAncestor((Component) e.getSource());
        JList<Reminder> list = view.getJList();
        int index = list.locationToIndex(e.getPoint());
        if (index >= 0) {
            Rectangle cellBounds = list.getCellBounds(index, index);
            Reminder r = list.getModel().getElementAt(index);
            boolean clickOnCheckbox = e.getX() > cellBounds.x + cellBounds.width - 30;
            boolean middleClick = e.getButton() == MouseEvent.BUTTON2;

            if (clickOnCheckbox || middleClick)
                controller.handleToggleDone(r);
            else if (e.getClickCount() == 2)
                controller.handleView();
        }
    }
}

