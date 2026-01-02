// === File: src/fr/iutfbleau/reminder/model/Reminder.java === //
package fr.iutfbleau.reminder.model;

import java.io.Serializable;
import java.util.UUID;

/**
 * Classe modèle représentant un rappel StickyReminder.
 * Contient un titre, un contenu, un thème de couleur, un rang et un état de complétion.
 *
 * @author Clément Laporte
 * @author Jéremy Cayron
 * @version 2.2
 */
public class Reminder implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Identifiant unique du rappel. */
    private final String id;

    /** Titre du rappel (max 50 caractères). */
    private String title;

    /** Contenu du rappel (max 200 caractères). */
    private String content;

    /** Thème de couleur du rappel. */
    private Theme theme;

    /** Rang d’affichage dans la liste (rang minimum = 1). */
    private int rank;

    /** État du rappel : terminé ou non. */
    private boolean done;

    /**
     * Constructeur de création standard.
     *
     * @param title   le titre du rappel
     * @param content le contenu du rappel
     * @param theme   le thème de couleur
     * @param rank    le rang d’affichage
     */
    public Reminder(String title, String content, Theme theme, int rank) {
        this.id = UUID.randomUUID().toString();
        setTitle(title);
        setContent(content);
        this.theme = theme == null ? Theme.ORANGE : theme;
        this.rank = rank;
        this.done = false;
    }

    /**
     * Constructeur complet (utilisé lors de la lecture depuis la base de données).
     *
     * @param id      identifiant unique existant
     * @param title   titre
     * @param content contenu
     * @param theme   thème de couleur
     * @param rank    rang d’affichage
     * @param done    état (fait ou non)
     */
    public Reminder(String id, String title, String content, Theme theme, int rank, boolean done) {
        this.id = id;
        setTitle(title);
        setContent(content);
        this.theme = theme == null ? Theme.ORANGE : theme;
        this.rank = rank;
        this.done = done;
    }

    /** @return identifiant unique du rappel */
    public String getId() { return id; }

    /** @return le titre du rappel */
    public String getTitle() { return title; }

    /**
     * Définit le titre du rappel (tronqué à 50 caractères max).
     *
     * @param title le nouveau titre
     */
    public void setTitle(String title) {
        if (title == null) title = "";
        if (title.length() > 50) title = title.substring(0, 50);
        this.title = title;
    }

    /** @return le contenu du rappel */
    public String getContent() { return content; }

    /**
     * Définit le contenu du rappel (tronqué à 200 caractères max).
     *
     * @param content le texte du rappel
     */
    public void setContent(String content) {
        if (content == null) content = "";
        if (content.length() > 200) content = content.substring(0, 200);
        this.content = content;
    }

    /** @return le thème du rappel */
    public Theme getTheme() { return theme; }

    /** @param theme le nouveau thème (non nul) */
    public void setTheme(Theme theme) { if (theme != null) this.theme = theme; }

    /** @return le rang du rappel */
    public int getRank() { return rank; }

    /** @param rank nouveau rang du rappel */
    public void setRank(int rank) { this.rank = rank; }

    /** @return true si le rappel est terminé */
    public boolean isDone() { return done; }

    /** @param done définit si le rappel est terminé */
    public void setDone(boolean done) { this.done = done; }

    @Override
    public String toString() {
        return title == null || title.isEmpty()
                ? "(sans titre)"
                : title + (done ? " (fait)" : "");
    }
}


