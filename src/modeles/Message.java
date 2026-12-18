//Représente un mp
package modeles;

import java.time.LocalDateTime;

public class Message {
    private final int id;
    private final int expediteurId;
    private final int destinataireId;
    private final String contenu;
    private final LocalDateTime dateEnvoi;
    private boolean lu;

    public Message(int id, int expediteurId, int destinataireId, String contenu, LocalDateTime dateEnvoi) {
        this.id = id;
        this.expediteurId = expediteurId;
        this.destinataireId = destinataireId;
        this.contenu = contenu;
        this.dateEnvoi = dateEnvoi;
        this.lu = false;
    }

    public int getId() {
        return id;
    }

    public int getExpediteurId() {
        return expediteurId;
    }

    public int getDestinataireId() {
        return destinataireId;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public boolean isLu() {
        return lu;
    }

    public void setLu(boolean lu) {
        this.lu = lu;
    }
}
