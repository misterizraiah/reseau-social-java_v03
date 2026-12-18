//Représente une publication
package modeles;

import java.time.LocalDateTime;
import structures.ListeSimple;

public class Publication {
    private final int id;
    private String contenu;
    private final LocalDateTime datePublication;
    private final int auteurId;
    /** Identifiants des utilisateurs ayant aimé (évite les doubles « J'aime »). */
    private final ListeSimple<Integer> aimePar = new ListeSimple<>();

    public Publication(int id, String contenu, LocalDateTime datePublication, int auteurId) {
        this.id = id;
        this.contenu = contenu;
        this.datePublication = datePublication;
        this.auteurId = auteurId;
    }

    public int getId() {
        return id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public int getAuteurId() {
        return auteurId;
    }

    public int getNbJaime() {
        return aimePar.taille();
    }

    public boolean estAimePar(int utilisateurId) {
        return aimePar.contient(x -> x == utilisateurId);
    }

    public boolean aimer(int utilisateurId) {
        if (estAimePar(utilisateurId)) {
            return false;
        }
        aimePar.ajouter(utilisateurId);
        return true;
    }

    public boolean retirerJaime(int utilisateurId) {
        return aimePar.supprimer(x -> x == utilisateurId);
    }
}
