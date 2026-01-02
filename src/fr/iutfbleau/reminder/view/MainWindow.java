// === File: src/fr/iutfbleau/reminder/view/MainWindow.java === //
package fr.iutfbleau.reminder.view;

import fr.iutfbleau.reminder.model.Reminder;
import fr.iutfbleau.reminder.controller.MainController;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.List;

/**
 * Fenêtre principale de l'application StickyReminders.
 * Elle affiche la liste des rappels et les boutons d'action associés.
 * La logique des actions est déléguée au {@link MainController}.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 2.5
 */
public class MainWindow extends JFrame {

    /** Modèle de données pour la liste des rappels. */
    private final DefaultListModel<Reminder> listModel = new DefaultListModel<>();

    /** Liste graphique affichant les rappels. */
    private final JList<Reminder> jList = new JList<>(listModel);

    /** Boutons d’action principaux. */
    private final JButton btnNew = new JButton("Nouveau");
    private final JButton btnView = new JButton("Voir");
    private final JButton btnEdit = new JButton("Modifier");
    private final JButton btnDelete = new JButton("Supprimer");

    /** Icônes d’interface (chargées depuis /res). */
    private final ImageIcon iconClose;
    private final ImageIcon iconDelete;
    private final ImageIcon iconSelect;

    /** Contrôleur principal lié à cette vue. */
    private MainController controller;

    /**
     * Constructeur : initialise la fenêtre principale et charge les icônes.
     */
    public MainWindow() {
        super("Sticky Reminders");

        iconClose = loadIcon("/res/close.png");
        iconDelete = loadIcon("/res/delete.png");
        iconSelect = loadIcon("/res/select.png");

        initUI();
    }

    /**
     * Charge une icône à partir du dossier /res.
     *
     * @param path chemin relatif de l’image
     * @return ImageIcon ou null si non trouvée
     */
    private ImageIcon loadIcon(String path) {
        URL url = getClass().getResource(path);
        if (url == null) {
            System.err.println("⚠️ Image introuvable : " + path);
            return null;
        }
        return new ImageIcon(url);
    }

    /**
     * Initialise l’interface graphique principale.
     * Configure la disposition, les boutons et la liste des rappels.
     */
    private void initUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setAlwaysOnTop(true);
        setSize(580, 400);
        setMinimumSize(new Dimension(500, 320));
        setLocationRelativeTo(null);

        jList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jList.setCellRenderer(new ReminderRenderer());
        jList.setFixedCellHeight(40);

        JScrollPane scrollPane = new JScrollPane(jList);
        add(scrollPane, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.add(btnNew);
        controls.add(btnView);
        controls.add(btnEdit);
        controls.add(btnDelete);
        add(controls, BorderLayout.SOUTH);
    }

    /**
     * Injecte le contrôleur principal, et attache les listeners correspondants.
     *
     * @param controller contrôleur principal
     */
    public void setController(MainController controller) {
        this.controller = controller;
        addListeners();
    }

    /** Ajoute les écouteurs d’événements aux boutons et à la fenêtre. */
    private void addListeners() {
        btnNew.addActionListener(e -> controller.handleNew());
        btnView.addActionListener(e -> controller.handleView());
        btnEdit.addActionListener(e -> controller.handleEdit());
        btnDelete.addActionListener(e -> controller.handleDelete());
        addWindowListener(controller.getWindowController());
        jList.addMouseListener(controller.getMouseController());
    }

    /** @return le rappel actuellement sélectionné dans la liste */
    public Reminder getSelectedReminder() {
        return jList.getSelectedValue();
    }

    /**
     * Met à jour la liste affichée des rappels.
     *
     * @param reminders liste des rappels à afficher
     */
    public void refreshList(List<Reminder> reminders) {
        listModel.clear();
        for (Reminder r : reminders) listModel.addElement(r);
    }

    // === Accesseurs pour les icônes et la liste ===

    public ImageIcon getIconClose() { return iconClose; }
    public ImageIcon getIconDelete() { return iconDelete; }
    public ImageIcon getIconSelect() { return iconSelect; }
    public JList<Reminder> getJList() { return jList; }
}
