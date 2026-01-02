// === File: src/fr/iutfbleau/reminder/view/ReminderDialog.java === //
package fr.iutfbleau.reminder.view;

import fr.iutfbleau.reminder.model.*;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Fenêtre modale permettant de créer, modifier ou consulter un rappel.
 * Cette classe adapte automatiquement son apparence selon le mode (édition/lecture)
 * et la couleur du thème du rappel.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 2.6
 */
public class ReminderDialog extends JDialog {

    /** Champs texte pour le titre. */
    private final JTextField titleField = new JTextField(30);

    /** Zone de texte pour le contenu. */
    private final JTextArea contentArea = new JTextArea(6, 30);

    /** Case à cocher indiquant si le rappel est terminé. */
    private final JCheckBox doneBox = new JCheckBox("Rappel terminé");

    /** Sélecteur du thème de couleur. */
    private final JComboBox<Theme> themeCombo = new JComboBox<>(Theme.values());

    /** Sélecteur numérique du rang du rappel. */
    private final JSpinner rankSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));

    /** Indique si le dialogue a été validé. */
    private boolean confirmed = false;

    /** Référence au rappel en cours d’édition. */
    private Reminder reminder;

    /** Icônes pour les messages d’erreur. */
    private final ImageIcon iconError;
    private final ImageIcon iconError2;
    private final ImageIcon iconRangError;

    /**
     * Constructeur de la boîte de dialogue.
     *
     * @param owner     fenêtre parente
     * @param title     titre de la fenêtre
     * @param reminder  rappel concerné (null si nouveau)
     * @param editable  true pour édition, false pour lecture seule
     */
    public ReminderDialog(Window owner, String title, Reminder reminder, boolean editable) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.reminder = reminder;

        iconError = loadIcon("/res/error.png");
        iconError2 = loadIcon("/res/error2.png");
        iconRangError = loadIcon("/res/rang.png");

        initUI(editable);
        setMinimumSize(new Dimension(400, 480));
        setLocationRelativeTo(owner);
    }

    /** Charge une icône à partir du dossier res. */
    private ImageIcon loadIcon(String path) {
        URL url = getClass().getResource(path);
        return url == null ? null : new ImageIcon(url);
    }

    /**
     * Initialise les composants du dialogue selon le mode (édition ou visualisation).
     *
     * @param editable true si le rappel est modifiable
     */
    private void initUI(boolean editable) {
        setLayout(new BorderLayout(10, 10));

        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1.0;

        int row = 0;

        // Mode lecture → couleur du fond selon le thème
        if (!editable && reminder != null) {
            Color bg = reminder.getTheme().getColor();
            getContentPane().setBackground(bg);
            fields.setBackground(bg);
            doneBox.setBackground(bg);
            doneBox.setForeground(Color.DARK_GRAY);
            titleField.setBackground(Color.WHITE);
            titleField.setForeground(Color.BLACK);
            contentArea.setBackground(Color.WHITE);
            contentArea.setForeground(Color.BLACK);
        }

        if (!editable) {
            addField(fields, c, row++, "Titre :", titleField);
            titleField.setEditable(false);
            addField(fields, c, row++, "État :", doneBox);
            doneBox.setEnabled(false);

            c.gridx = 0; c.gridy = row; c.gridwidth = 2;
            fields.add(new JLabel("Contenu :"), c); row++;
            c.gridx = 0; c.gridy = row; c.gridwidth = 2;
            c.weighty = 1.0;
            JScrollPane sp = new JScrollPane(contentArea);
            fields.add(sp, c);
            contentArea.setEditable(false);
        } else {
            addField(fields, c, row++, "Titre (<=50) :", titleField);
            c.gridx = 0; c.gridy = row; c.gridwidth = 2;
            fields.add(new JLabel("Contenu (<=200) :"), c);
            row++;
            c.gridx = 0; c.gridy = row; c.gridwidth = 2;
            c.weighty = 1.0;
            JScrollPane sp = new JScrollPane(contentArea);
            fields.add(sp, c);
            contentArea.setLineWrap(true);
            contentArea.setWrapStyleWord(true);
            row++; c.weighty = 0;
            addField(fields, c, row++, "Thème :", themeCombo);
            addField(fields, c, row++, "Rang :", rankSpinner);
            addField(fields, c, row++, "État :", doneBox);
        }

        add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Annuler");
        buttons.add(ok);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        if (reminder != null) {
            titleField.setText(reminder.getTitle());
            contentArea.setText(reminder.getContent());
            themeCombo.setSelectedItem(reminder.getTheme());
            rankSpinner.setValue(reminder.getRank());
            doneBox.setSelected(reminder.isDone());
        }

        // Gestion du clic sur OK
        ok.addActionListener(e -> {
            if (!editable) { dispose(); return; }

            String t = titleField.getText().trim();
            String cont = contentArea.getText().trim();
            if (t.isEmpty()) { showError("Le titre ne peut pas être vide.", iconError2); return; }
            if (t.length() > 50) { showError("Le titre ne peut pas dépasser 50 caractères.", iconError); return; }
            if (cont.length() > 200) { showError("Le contenu ne peut pas dépasser 200 caractères.", iconError); return; }

            int rk = (Integer) rankSpinner.getValue();
            if (rk < 1) { showError("Le rang doit être au moins 1.", iconRangError); return; }

            Theme th = (Theme) themeCombo.getSelectedItem();
            boolean done = doneBox.isSelected();

            if (reminder == null) reminder = new Reminder(t, cont, th, rk);
            else {
                reminder.setTitle(t);
                reminder.setContent(cont);
                reminder.setTheme(th);
                reminder.setRank(rk);
            }
            reminder.setDone(done);
            confirmed = true;
            dispose();
        });

        cancel.addActionListener(e -> dispose());
    }

    /** Ajoute un champ avec label à un panneau de formulaire. */
    private void addField(JPanel panel, GridBagConstraints c, int row, String label, Component comp) {
        c.gridy = row; c.gridx = 0; c.gridwidth = 1; c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1.0;
        panel.add(comp, c);
    }

    /** Affiche une boîte de dialogue d’erreur. */
    private void showError(String msg, ImageIcon icon) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE, icon);
    }

    /** @return true si l’utilisateur a confirmé la saisie */
    public boolean isConfirmed() { return confirmed; }

    /** @return le rappel créé ou modifié */
    public Reminder getReminder() { return reminder; }
}
