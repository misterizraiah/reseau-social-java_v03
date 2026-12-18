package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import modeles.Utilisateur;
import services.ReseauSocial;
import structures.ListeSimple;

/** Panneau commun : barre de boutons en haut, zone de texte en bas. */
public abstract class PanneauBase extends JPanel {
    protected final ReseauSocial reseau;
    protected final Session session;
    protected final JTextArea sortie = new JTextArea();
    private final JPanel barre = new JPanel(new GridLayout(0, 4, 6, 6));

    protected PanneauBase(ReseauSocial reseau, Session session) {
        this.reseau = reseau;
        this.session = session;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        sortie.setEditable(false);
        sortie.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        sortie.setLineWrap(true);
        sortie.setWrapStyleWord(true);
        add(barre, BorderLayout.NORTH);
        add(new JScrollPane(sortie), BorderLayout.CENTER);
    }

    protected void bouton(String texte, Runnable action) {
        JButton b = new JButton(texte);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (IllegalArgumentException ex) {
                erreur(ex.getMessage());
            }
        });
        barre.add(b);
    }

    protected void afficher(String texte) {
        sortie.setText(texte);
        sortie.setCaretPosition(0);
    }

    protected void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    protected void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Retourne l'utilisateur connecté, ou null (avec un message) s'il n'y en a pas. */
    protected Utilisateur moi() {
        Utilisateur u = session.getCourant();
        if (u == null) {
            erreur("Veuillez d'abord vous connecter (menu Compte).");
        }
        return u;
    }

    protected String saisie(String question) {
        String s = JOptionPane.showInputDialog(this, question);
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    protected Integer saisieEntier(String question) {
        String s = saisie(question);
        if (s == null) {
            return null;
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            erreur("Veuillez saisir un nombre entier.");
            return null;
        }
    }

    /** Demande un pseudo et retourne l'utilisateur correspondant (null si annulé ou inconnu). */
    protected Utilisateur saisieUtilisateur(String question) {
        String pseudo = saisie(question);
        if (pseudo == null) {
            return null;
        }
        if (pseudo.startsWith("@")) {
            pseudo = pseudo.substring(1);
        }
        Utilisateur u = reseau.rechercherParPseudo(pseudo);
        if (u == null) {
            erreur("Aucun utilisateur avec le pseudo « " + pseudo + " ».");
        }
        return u;
    }

    protected String listeUtilisateurs(String titre, ListeSimple<Utilisateur> liste) {
        StringBuilder sb = new StringBuilder(titre).append(" (").append(liste.taille()).append(")\n");
        for (Utilisateur u : liste) {
            sb.append("  - ").append(u).append('\n');
        }
        return sb.toString();
    }

    /** Appelé quand l'utilisateur connecté change ou quand on revient sur l'onglet. */
    public void rafraichir() {
    }
}
