//Représente un user
package modeles;

import java.time.LocalDate;
import structures.File;
import structures.ListeCirculaire;
import structures.ListeSimple;
import structures.Pile;

public class Utilisateur {
    private final int id;
    private String nom;
    private String prenom;
    private String pseudo;
    private String email;
    private String motDePasse;
    private final LocalDate dateInscription;
    private String biographie;

    // Structures de données propres à chaque utilisateur
    private final ListeSimple<Publication> publications = new ListeSimple<>();
    private final File<Message> messagesRecus = new File<>();
    private final ListeSimple<Message> messagesTraites = new ListeSimple<>();
    private final ListeSimple<Message> messagesEnvoyes = new ListeSimple<>();
    private final Pile<Integer> historique = new Pile<>();
    private final ListeCirculaire<Story> stories = new ListeCirculaire<>();

    public Utilisateur(int id, String nom, String prenom, String pseudo, String email,
                       String motDePasse, LocalDate dateInscription, String biographie) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.pseudo = pseudo;
        this.email = email;
        this.motDePasse = motDePasse;
        this.dateInscription = dateInscription;
        this.biographie = biographie;
    }

    /** Utilisateur « sonde » servant uniquement à chercher par identifiant dans l'arbre. */
    public static Utilisateur sonde(int id) {
        return new Utilisateur(id, "", "", "", "", "", LocalDate.now(), "");
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public String getBiographie() {
        return biographie;
    }

    public void setBiographie(String biographie) {
        this.biographie = biographie;
    }

    public ListeSimple<Publication> getPublications() {
        return publications;
    }

    public File<Message> getMessagesRecus() {
        return messagesRecus;
    }

    public ListeSimple<Message> getMessagesTraites() {
        return messagesTraites;
    }

    public ListeSimple<Message> getMessagesEnvoyes() {
        return messagesEnvoyes;
    }

    public Pile<Integer> getHistorique() {
        return historique;
    }

    public ListeCirculaire<Story> getStories() {
        return stories;
    }

    @Override
    public String toString() {
        return "#" + id + " @" + pseudo + " (" + prenom + " " + nom + ")";
    }
}
