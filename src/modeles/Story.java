//Représente un story
package modeles;

import java.time.LocalDateTime;

public class Story {
    public static final int DUREE_VALIDITE_HEURES = 24;

    private final int id;
    private final String texte;
    private final LocalDateTime datePublication;
    private final int auteurId;

    public Story(int id, String texte, LocalDateTime datePublication, int auteurId) {
        this.id = id;
        this.texte = texte;
        this.datePublication = datePublication;
        this.auteurId = auteurId;
    }

    public int getId() {
        return id;
    }

    public String getTexte() {
        return texte;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public int getAuteurId() {
        return auteurId;
    }

    public boolean estExpiree(LocalDateTime maintenant) {
        return maintenant.isAfter(datePublication.plusHours(DUREE_VALIDITE_HEURES));
    }
}
