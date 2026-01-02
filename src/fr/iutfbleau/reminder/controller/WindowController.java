// === File: src/fr/iutfbleau/reminder/controller/WindowController.java === //
package fr.iutfbleau.reminder.controller;

import fr.iutfbleau.reminder.model.ReminderStore;
import fr.iutfbleau.reminder.view.MainWindow;

import javax.swing.*;
import java.awt.event.*;

/**
 * Contrôleur de fenêtre principal.
 * Gère les interactions lors de la fermeture de l'application.
 * Affiche une boîte de dialogue de confirmation et ferme la connexion à la base.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 1.2
 */
public class WindowController extends WindowAdapter {

    private final MainWindow view;
    private final ReminderStore store;

    /**
     * Constructeur du contrôleur de fenêtre.
     *
     * @param view  la fenêtre principale
     * @param store le gestionnaire de base de données
     */
    public WindowController(MainWindow view, ReminderStore store) {
        this.view = view;
        this.store = store;
    }

    /**
     * Événement déclenché lors d'une tentative de fermeture de la fenêtre principale.
     * Propose à l'utilisateur de confirmer avant de quitter.
     *
     * @param e l'événement de fermeture
     */
    @Override
    public void windowClosing(WindowEvent e) {
        int choice = JOptionPane.showConfirmDialog(view,
                "Êtes-vous sûr de vouloir fermer l'application ?",
                "Confirmer la fermeture",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                view.getIconClose());
        if (choice == JOptionPane.YES_OPTION) {
            store.close();
            view.dispose();
        }
    }
}
