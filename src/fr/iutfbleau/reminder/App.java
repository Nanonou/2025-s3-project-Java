// === File: src/fr/iutfbleau/reminder/App.java === //
package fr.iutfbleau.reminder;

import fr.iutfbleau.reminder.model.*;
import fr.iutfbleau.reminder.view.*;
import fr.iutfbleau.reminder.controller.*;

import javax.swing.*;

/**
 * Classe principale du programme StickyReminders.
 * Initialise le modèle, la vue et le contrôleur,
 * puis lance l'interface graphique principale.
 *
 * @author Clément Laporte
 * @version 1.3
 */
public class App {

    /**
     * Point d'entrée principal de l'application.
     * Configure la fenêtre principale.
     *
     * @param args arguments de ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // Paramètres de connexion MariaDB (phpMyAdmin)
            String host = "dwarves.iut-fbleau.fr";
            String user = "laportec";
            String password = ""; // LE MDP A ÉTÉ RETIRÉ ICI (DONC l'appli ne fonctionne plus sans celui ci)

            ReminderStore store = new ReminderStore(host, user, password);
            MainWindow view = new MainWindow();
            new MainController(store, view);
            view.setVisible(true);
        });
    }
}
