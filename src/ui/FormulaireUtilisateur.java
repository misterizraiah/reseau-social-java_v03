package ui;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import modeles.Utilisateur;

/** Formulaire d'inscription / de modification de profil. */
public class FormulaireUtilisateur {

    /** Retourne {nom, prenom, pseudo, email, motDePasse, biographie} ou null si annulé. */
    public static String[] afficher(Component parent, String titre, Utilisateur existant) {
        JTextField nom = new JTextField(existant == null ? "" : existant.getNom(), 20);
        JTextField prenom = new JTextField(existant == null ? "" : existant.getPrenom(), 20);
        JTextField pseudo = new JTextField(existant == null ? "" : existant.getPseudo(), 20);
        JTextField email = new JTextField(existant == null ? "" : existant.getEmail(), 20);
        JPasswordField mdp = new JPasswordField(existant == null ? "" : existant.getMotDePasse(), 20);
        JTextArea bio = new JTextArea(existant == null ? "" : existant.getBiographie(), 4, 20);
        bio.setLineWrap(true);
        Object[] contenu = {
            "Nom :", nom, "Prénom :", prenom, "Pseudo (unique) :", pseudo, "Email :", email,
            "Mot de passe :", mdp, "Biographie :", new JScrollPane(bio)
        };
        int choix = JOptionPane.showConfirmDialog(parent, contenu, titre,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choix != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String[] {nom.getText(), prenom.getText(), pseudo.getText(), email.getText(),
            new String(mdp.getPassword()), bio.getText()};
    }
}
