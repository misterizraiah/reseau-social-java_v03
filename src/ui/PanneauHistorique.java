package ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import modeles.Utilisateur;

/** Interface de consultation de l'historique des profils visites. */
public class PanneauHistorique extends PanneauBase {

    public PanneauHistorique(services.ReseauSocial reseau, Session session) {
        super(reseau, session);

        sortie.setFont(new Font("SansSerif", Font.PLAIN, 15));
        sortie.setBackground(Color.WHITE);
        sortie.setForeground(new Color(35, 45, 60));
        sortie.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        bouton("＋ Consulter un profil", this::consulter);
        bouton("◷ Actualiser l'historique", this::historique);
        bouton("← Profil précédent", this::retour);
        bouton("Voir le dernier profil", this::sommet);
        bouton("Supprimer la dernière visite", this::depiler);
        bouton("Vider l'historique", this::vider);
        bouton("État de l'historique", this::estVide);

        afficherEtatInitial();
    }

    private void afficherEtatInitial() {
        Utilisateur utilisateur = session.getCourant();
        if (utilisateur == null) {
            afficher("HISTORIQUE DES PROFILS\n\nConnecte-toi pour consulter les profils visités et retrouver tes dernières consultations.");
        } else {
            afficherResume(utilisateur);
        }
    }

    private void afficherResume(Utilisateur utilisateur) {
        StringBuilder texte = new StringBuilder();
        texte.append("HISTORIQUE DES PROFILS\n");
        texte.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        texte.append("@ ").append(utilisateur.getPseudo()).append("\n");
        texte.append(" ").append(utilisateur.getHistorique().taille()).append(" profil(s) consulté(s)\n\n");
        texte.append("TES DERNIÈRES CONSULTATIONS\n\n");

        int numero = 1;
        for (Integer id : utilisateur.getHistorique()) {
            texte.append(numero++).append(".  @").append(reseau.pseudoDe(id))
                 .append("   ·   ID ").append(id).append('\n');
        }
        if (utilisateur.getHistorique().estVide()) {
            texte.append("Tu n'as pas encore consulté de profil.\n");
            texte.append("Utilise « Consulter un profil » pour commencer.");
        }
        afficher(texte.toString());
    }

    @Override
    public void rafraichir() {
        afficherEtatInitial();
    }

    private void consulter() {
        Utilisateur moi = moi();
        if (moi == null) return;

        Utilisateur cible = saisieUtilisateur("Saisis le pseudo du profil à consulter :");
        if (cible == null) return;

        reseau.consulterProfil(moi.getId(), cible.getId());
        afficher("PROFIL CONSULTÉ\n\n" + reseau.decrireDetail(cible)
                + "\n\nCette visite a été ajoutée au sommet de ton historique.");
    }

    private void historique() {
        Utilisateur utilisateur = moi();
        if (utilisateur != null) afficherResume(utilisateur);
    }

    private void retour() {
        Utilisateur moi = moi();
        if (moi == null) return;

        Utilisateur precedent = reseau.retourProfilPrecedent(moi.getId());
        if (precedent == null) {
            info("Aucun profil précédent dans l'historique.");
        } else {
            afficher("PROFIL PRÉCÉDENT\n\n" + reseau.decrireDetail(precedent));
        }
    }

    private void sommet() {
        Utilisateur utilisateur = moi();
        if (utilisateur == null) return;

        Integer id = utilisateur.getHistorique().sommet();
        if (id == null) {
            info("L'historique est vide.");
        } else {
            afficher("DERNIER PROFIL CONSULTÉ\n\n@" + reseau.pseudoDe(id) + "\nID : " + id);
        }
    }

    private void depiler() {
        Utilisateur utilisateur = moi();
        if (utilisateur == null) return;

        Integer id = utilisateur.getHistorique().sommet();
        if (id == null) {
            info("L'historique est déjà vide.");
            return;
        }
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer la dernière consultation (@" + reseau.pseudoDe(id) + ") ?",
                "Confirmer la suppression", JOptionPane.YES_NO_OPTION);
        if (choix == JOptionPane.YES_OPTION) {
            utilisateur.getHistorique().depiler();
            afficherResume(utilisateur);
        }
    }

    private void vider() {
        Utilisateur utilisateur = moi();
        if (utilisateur == null) return;
        if (utilisateur.getHistorique().estVide()) {
            info("L'historique est déjà vide.");
            return;
        }
        int choix = JOptionPane.showConfirmDialog(this,
                "Veux-tu vraiment supprimer tout ton historique ?",
                "Vider l'historique", JOptionPane.YES_NO_OPTION);
        if (choix == JOptionPane.YES_OPTION) {
            utilisateur.getHistorique().vider();
            afficherResume(utilisateur);
        }
    }

    private void estVide() {
        Utilisateur utilisateur = moi();
        if (utilisateur == null) return;
        int taille = utilisateur.getHistorique().taille();
        afficher(taille == 0 ? "HISTORIQUE VIDE\n\nAucune consultation enregistrée."
                : "HISTORIQUE NON VIDE\n\n" + taille + " profil(s) enregistré(s).");
    }
}
