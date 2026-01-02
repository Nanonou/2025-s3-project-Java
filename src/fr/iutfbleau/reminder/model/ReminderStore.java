// === File: src/fr/etu/reminder/model/ReminderStore.java === //
package fr.iutfbleau.reminder.model;

import java.sql.*;
import java.util.*;
import javax.swing.*;
import java.net.URL;

/**
 * Gère la persistance des rappels dans une base de données MariaDB.
 * Implémente les opérations CRUD : Create, Read, Update, Delete.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 2.3
 */
public class ReminderStore {

    /** Connexion JDBC active vers la base. */
    private Connection cnx;

    /** Icône d’erreur affichée en cas de problème SQL. */
    private final ImageIcon iconLoadError;

    /**
     * Constructeur : établit la connexion à la base de données.
     *
     * @param host     hôte du serveur MariaDB
     * @param user     nom d’utilisateur
     * @param password mot de passe
     */
    public ReminderStore(String host, String user, String password) {
        this.iconLoadError = loadIcon("/res/load_error.png");
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            String url = "jdbc:mariadb://" + host + "/" + user;
            cnx = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connexion réussie.");
        } catch (ClassNotFoundException e) {
            showError("Pilote MariaDB introuvable.", e);
        } catch (SQLException e) {
            showError("Connexion à la base impossible.", e);
        }
    }

    /**
     * Crée un nouveau rappel dans la base.
     *
     * @param title   titre
     * @param content contenu
     * @param theme   thème de couleur
     * @param rank    rang d’affichage
     * @return le rappel créé
     */
    public Reminder create(String title, String content, Theme theme, int rank) {
        Reminder r = new Reminder(title, content, theme, rank);
        String sql = "INSERT INTO stickyreminder (id, title, content, theme, rank, done) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = cnx.prepareStatement(sql)) {
            pst.setString(1, r.getId());
            pst.setString(2, r.getTitle());
            pst.setString(3, r.getContent());
            pst.setString(4, r.getTheme().name());
            pst.setInt(5, r.getRank());
            pst.setBoolean(6, r.isDone());
            pst.executeUpdate();
        } catch (SQLException e) {
            showError("Erreur lors de la création du rappel", e);
        }
        return r;
    }

    /**
     * Lit tous les rappels stockés en base.
     *
     * @return liste des rappels
     */
    public List<Reminder> readAll() {
        List<Reminder> list = new ArrayList<>();
        String sql = "SELECT * FROM stickyreminder";
        try (PreparedStatement pst = cnx.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                list.add(new Reminder(
                        rs.getString("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        Theme.valueOf(rs.getString("theme")),
                        rs.getInt("rank"),
                        rs.getBoolean("done")
                ));
            }
        } catch (SQLException e) {
            showError("Erreur lors de la lecture des rappels", e);
        }
        return list;
    }

    /**
     * Met à jour un rappel existant.
     *
     * @param r le rappel à mettre à jour
     * @return true si la mise à jour a réussi
     */
    public boolean update(Reminder r) {
        String sql = "UPDATE stickyreminder SET title=?, content=?, theme=?, rank=?, done=? WHERE id=?";
        try (PreparedStatement pst = cnx.prepareStatement(sql)) {
            pst.setString(1, r.getTitle());
            pst.setString(2, r.getContent());
            pst.setString(3, r.getTheme().name());
            pst.setInt(4, r.getRank());
            pst.setBoolean(5, r.isDone());
            pst.setString(6, r.getId());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            showError("Erreur lors de la mise à jour du rappel", e);
            return false;
        }
    }

    /**
     * Supprime un rappel par son identifiant.
     *
     * @param id identifiant du rappel
     * @return true si la suppression a réussi
     */
    public boolean delete(String id) {
        String sql = "DELETE FROM stickyreminder WHERE id=?";
        try (PreparedStatement pst = cnx.prepareStatement(sql)) {
            pst.setString(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            showError("Erreur lors de la suppression du rappel", e);
            return false;
        }
    }

    /** Ferme la connexion JDBC. */
    public void close() {
        try {
            if (cnx != null && !cnx.isClosed()) {
                cnx.close();
                System.out.println("✅ Connexion fermée.");
            }
        } catch (SQLException e) {
            System.err.println("⚠️ Erreur lors de la fermeture : " + e.getMessage());
        }
    }

    // ---- Méthodes utilitaires internes ----

    /** Affiche une erreur SQL via une boîte de dialogue. */
    private void showError(String msg, Exception e) {
        JOptionPane.showMessageDialog(null,
                msg + "\n" + e.getMessage(),
                "Erreur base de données",
                JOptionPane.ERROR_MESSAGE,
                iconLoadError);
    }

    /** Charge une icône d’erreur à partir des ressources. */
    private ImageIcon loadIcon(String path) {
        try {
            URL url = getClass().getResource(path);
            return (url != null) ? new ImageIcon(url) : null;
        } catch (Exception ex) {
            return null;
        }
    }
}

