package ui;


import modeles.Utilisateur;

/** Mémorise l'utilisateur actuellement connecté. */
public class Session {
    private Utilisateur courant;

    public Utilisateur getCourant() {
        return courant;
    }

    public void setCourant(Utilisateur courant) {
        this.courant = courant;
    }
}
