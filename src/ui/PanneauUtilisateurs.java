package ui;

import javax.swing.JOptionPane;
import modeles.Utilisateur;
import services.ReseauSocial;
import structures.ListeSimple;

public class PanneauUtilisateurs extends PanneauBase {

    public PanneauUtilisateurs(ReseauSocial reseau, Session session) {
        super(reseau, session);
        bouton("Inscrire un utilisateur", this::inscrire);
        bouton("Modifier mon profil", this::modifier);
        bouton("Supprimer mon compte", this::supprimer);
        bouton("Afficher la liste (ordre croissant)", this::rafraichir);
        bouton("Rechercher par identifiant", this::parId);
        bouton("Rechercher par pseudo", this::parPseudo);
        bouton("Parcours infixe", () -> parcours("Parcours infixe", reseau.parcoursInfixe()));
        bouton("Parcours préfixe", () -> parcours("Parcours préfixe", reseau.parcoursPrefixe()));
        bouton("Parcours postfixe", () -> parcours("Parcours postfixe", reseau.parcoursPostfixe()));
        rafraichir();
    }

    private void inscrire() {
        String[] f = FormulaireUtilisateur.afficher(this, "Inscription", null);
        if (f == null) {
            return;
        }
        Utilisateur u = reseau.inscrire(f[0], f[1], f[2], f[3], f[4], f[5]);
        info("Inscription réussie : " + u);
        rafraichir();
    }

    private void modifier() {
        Utilisateur moi = moi();
        if (moi == null) {
            return;
        }
        String[] f = FormulaireUtilisateur.afficher(this, "Modifier mon profil", moi);
        if (f == null) {
            return;
        }
        reseau.modifierProfil(moi.getId(), f[0], f[1], f[2], f[3], f[4], f[5]);
        info("Profil mis à jour.");
        rafraichir();
    }

    private void supprimer() {
        Utilisateur moi = moi();
        if (moi == null) {
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Supprimer définitivement le compte @" + moi.getPseudo() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            reseau.supprimerCompte(moi.getId());
            session.setCourant(null);
            info("Compte supprimé. Vous êtes déconnecté.");
            rafraichir();
            firePropertyChange("session", false, true);
        }
    }

    private void parId() {
        Integer id = saisieEntier("Identifiant à rechercher :");
        if (id == null) {
            return;
        }
        Utilisateur u = reseau.rechercherParId(id);
        afficher(u == null ? "Aucun utilisateur avec l'identifiant " + id + "." : reseau.decrireDetail(u));
    }

    private void parPseudo() {
        String p = saisie("Pseudo à rechercher :");
        if (p == null) {
            return;
        }
        Utilisateur u = reseau.rechercherParPseudo(p.startsWith("@") ? p.substring(1) : p);
        afficher(u == null ? "Aucun utilisateur avec le pseudo « " + p + " »." : reseau.decrireDetail(u));
    }

    private void parcours(String titre, ListeSimple<Utilisateur> l) {
        afficher(listeUtilisateurs(titre, l));
    }

    @Override
    public void rafraichir() {
        afficher(listeUtilisateurs("Utilisateurs (ordre croissant des identifiants)", reseau.listerUtilisateurs()));
    }
}
