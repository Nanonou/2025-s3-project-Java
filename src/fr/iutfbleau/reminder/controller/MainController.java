// === File: src/fr/iutfbleau/reminder/controller/MainController.java === //
package fr.iutfbleau.reminder.controller;

import fr.iutfbleau.reminder.model.*;
import fr.iutfbleau.reminder.view.*;

import javax.swing.*;
import java.util.*;

/**
 * Contrôleur principal de l'application.
 * Gère les actions principales : création, édition, suppression et affichage des rappels.
 * Sert de lien entre le modèle {@link ReminderStore} et la vue {@link MainWindow}.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 1.3
 */
public class MainController {

    private final ReminderStore store;
    private final MainWindow view;
    private final WindowController windowController;
    private final MouseController mouseController;

    /**
     * Constructeur du contrôleur principal.
     *
     * @param store modèle de stockage (MariaDB)
     * @param view  fenêtre principale de l’application
     */
    public MainController(ReminderStore store, MainWindow view) {
        this.store = store;
        this.view = view;
        this.windowController = new WindowController(view, store);
        this.mouseController = new MouseController(this);

        view.setController(this);
        refreshList();
    }

    /** Crée un nouveau rappel via une fenêtre. */
    public void handleNew() {
        ReminderDialog dialog = new ReminderDialog(view, "Nouveau rappel", null, true);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Reminder r = dialog.getReminder();
            store.create(r.getTitle(), r.getContent(), r.getTheme(), r.getRank());
            refreshList();
        }
    }

    /** Ouvre la fenêtre de visualisation d’un rappel. */
    public void handleView() {
        Reminder sel = view.getSelectedReminder();
        if (sel == null) {
            JOptionPane.showMessageDialog(view, "Sélectionnez un rappel.",
                    "Information", JOptionPane.INFORMATION_MESSAGE, view.getIconSelect());
            return;
        }
        new ReminderDialog(view, "Voir rappel", sel, false).setVisible(true);
    }

    /** Permet de modifier un rappel existant. */
    public void handleEdit() {
        Reminder sel = view.getSelectedReminder();
        if (sel == null) {
            JOptionPane.showMessageDialog(view, "Sélectionnez un rappel.",
                    "Information", JOptionPane.INFORMATION_MESSAGE, view.getIconSelect());
            return;
        }
        ReminderDialog dialog = new ReminderDialog(view, "Modifier rappel", sel, true);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Reminder updated = dialog.getReminder();
            sel.setTitle(updated.getTitle());
            sel.setContent(updated.getContent());
            sel.setTheme(updated.getTheme());
            sel.setRank(updated.getRank());
            sel.setDone(updated.isDone());
            store.update(sel);
            refreshList();
        }
    }

    /** Supprime le rappel sélectionné après confirmation utilisateur. */
    public void handleDelete() {
        Reminder sel = view.getSelectedReminder();
        if (sel == null) {
            JOptionPane.showMessageDialog(view, "Sélectionnez un rappel à supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE, view.getIconSelect());
            return;
        }
        int ans = JOptionPane.showConfirmDialog(view, "Supprimer ce rappel ?",
                "Confirmer", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, view.getIconDelete());
        if (ans == JOptionPane.YES_OPTION) {
            store.delete(sel.getId());
            refreshList();
        }
    }

    /** Inverse l’état “fait/non fait” d’un rappel. */
    public void handleToggleDone(Reminder reminder) {
        reminder.setDone(!reminder.isDone());
        store.update(reminder);
        refreshList();
    }

    /** Recharge la liste complète des rappels triés. */
    public void refreshList() {
        List<Reminder> all = new ArrayList<>(store.readAll());
        all.sort(Comparator
                .comparing(Reminder::isDone)
                .thenComparingInt(Reminder::getRank)
                .thenComparing(Reminder::getTitle));
        view.refreshList(all);
    }

    public WindowController getWindowController() { return windowController; }
    public MouseController getMouseController() { return mouseController; }
}

