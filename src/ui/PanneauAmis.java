package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Box;
import javax.swing.BoxLayout;
import modeles.Utilisateur;
import services.ReseauSocial;
import structures.ListeSimple;

/** Interface de gestion des amis inspirée d'Instagram. */
public class PanneauAmis extends PanneauBase {
    private static final Color FOND = new Color(250, 250, 250);
    private static final Color BLANC = Color.WHITE;
    private static final Color TEXTE = new Color(38, 38, 38);
    private static final Color GRIS = new Color(125, 125, 125);
    private static final Color BLEU = new Color(0, 149, 246);
    private static final Color BORDURE = new Color(230, 230, 230);

    private final JPanel listeAmis = new JPanel();
    private final JPanel listeSuggestions = new JPanel();
    private final JTextField recherche = new JTextField();
    private final JLabel titreListe = new JLabel("Tes amis");
    private final JLabel nombreAmis = new JLabel("0 ami");
    private final JLabel statut = new JLabel(" ");

    public PanneauAmis(ReseauSocial reseau, Session session) {
        super(reseau, session);
        setLayout(new BorderLayout(0, 14));
        setBackground(FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel entete = new JPanel(new BorderLayout(10, 8));
        entete.setOpaque(false);
        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        JLabel titre = new JLabel("Amis");
        titre.setFont(new Font("SansSerif", Font.BOLD, 25));
        titre.setForeground(TEXTE);
        JLabel description = new JLabel("Retrouve les personnes avec qui tu partages MiniReseau.");
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(GRIS);
        textes.add(titre);
        textes.add(Box.createVerticalStrut(5));
        textes.add(description);
        JButton ajouter = boutonStyle("＋ Ajouter un ami", BLEU, BLANC);
        ajouter.addActionListener(e -> ajouterAmi());
        entete.add(textes, BorderLayout.CENTER);
        entete.add(ajouter, BorderLayout.EAST);
        add(entete, BorderLayout.NORTH);

        JPanel contenu = new JPanel(new BorderLayout(14, 0));
        contenu.setOpaque(false);

        JPanel panneauPrincipal = new JPanel(new BorderLayout(0, 10));
        panneauPrincipal.setBackground(BLANC);
        panneauPrincipal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(15, 15, 12, 15)));

        JPanel barre = new JPanel(new BorderLayout(10, 0));
        barre.setOpaque(false);
        JPanel infos = new JPanel();
        infos.setOpaque(false);
        infos.setLayout(new BoxLayout(infos, BoxLayout.Y_AXIS));
        titreListe.setFont(new Font("SansSerif", Font.BOLD, 16));
        titreListe.setForeground(TEXTE);
        nombreAmis.setFont(new Font("SansSerif", Font.PLAIN, 11));
        nombreAmis.setForeground(GRIS);
        infos.add(titreListe);
        infos.add(Box.createVerticalStrut(4));
        infos.add(nombreAmis);
        recherche.setFont(new Font("SansSerif", Font.PLAIN, 12));
        recherche.setPreferredSize(new Dimension(190, 36));
        recherche.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        recherche.setToolTipText("Rechercher un ami par pseudo");
        recherche.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { afficherAmis(); }
        });
        barre.add(infos, BorderLayout.WEST);
        barre.add(recherche, BorderLayout.EAST);

        listeAmis.setBackground(BLANC);
        listeAmis.setLayout(new GridLayout(0, 2, 10, 10));
        JScrollPane defilementAmis = new JScrollPane(listeAmis);
        defilementAmis.setBorder(BorderFactory.createEmptyBorder());
        defilementAmis.getViewport().setBackground(BLANC);
        defilementAmis.getVerticalScrollBar().setUnitIncrement(14);
        panneauPrincipal.add(barre, BorderLayout.NORTH);
        panneauPrincipal.add(defilementAmis, BorderLayout.CENTER);
        statut.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statut.setForeground(GRIS);
        panneauPrincipal.add(statut, BorderLayout.SOUTH);

        JPanel panneauSuggestions = new JPanel(new BorderLayout(0, 10));
        panneauSuggestions.setBackground(BLANC);
        panneauSuggestions.setPreferredSize(new Dimension(245, 0));
        panneauSuggestions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(15, 13, 12, 13)));
        JLabel titreSuggestions = new JLabel("Suggestions pour toi");
        titreSuggestions.setFont(new Font("SansSerif", Font.BOLD, 15));
        titreSuggestions.setForeground(TEXTE);
        listeSuggestions.setBackground(BLANC);
        listeSuggestions.setLayout(new BoxLayout(listeSuggestions, BoxLayout.Y_AXIS));
        panneauSuggestions.add(titreSuggestions, BorderLayout.NORTH);
        panneauSuggestions.add(new JScrollPane(listeSuggestions), BorderLayout.CENTER);

        contenu.add(panneauPrincipal, BorderLayout.CENTER);
        contenu.add(panneauSuggestions, BorderLayout.EAST);
        add(contenu, BorderLayout.CENTER);
        rafraichir();
    }

    @Override
    public void rafraichir() {
        afficherAmis();
        afficherSuggestions();
    }

    private void afficherAmis() {
        listeAmis.removeAll();
        Utilisateur moi = session.getCourant();
        if (moi == null) {
            nombreAmis.setText("Connexion requise");
            ajouterMessageVide(listeAmis, "Connecte-toi pour consulter ta liste d'amis.");
            listeAmis.revalidate();
            listeAmis.repaint();
            return;
        }
        ListeSimple<Utilisateur> amis = reseau.amisDe(moi.getId());
        String filtre = recherche.getText().trim().toLowerCase();
        int affiches = 0;
        for (Utilisateur ami : amis) {
            if (!ami.getPseudo().toLowerCase().contains(filtre)
                    && !(ami.getPrenom() + " " + ami.getNom()).toLowerCase().contains(filtre)) continue;
            listeAmis.add(creerCarteAmi(ami));
            affiches++;
        }
        nombreAmis.setText(amis.taille() + (amis.taille() > 1 ? " amis" : " ami"));
        if (affiches == 0) {
            ajouterMessageVide(listeAmis, filtre.isEmpty() ? "Tu n'as pas encore d'amis. Découvre les suggestions !"
                    : "Aucun ami ne correspond à ta recherche.");
        }
        statut.setText("Affichage de " + affiches + " / " + amis.taille() + " ami(s)  •  Relation réciproque");
        listeAmis.revalidate();
        listeAmis.repaint();
    }

    private JPanel creerCarteAmi(Utilisateur ami) {
        JPanel carte = new JPanel(new BorderLayout(9, 7));
        carte.setBackground(BLANC);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(11, 10, 10, 10)));
        JLabel avatar = new JLabel(initiales(ami), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(235, 242, 250));
        avatar.setForeground(new Color(55, 95, 145));
        avatar.setFont(new Font("SansSerif", Font.BOLD, 15));
        avatar.setPreferredSize(new Dimension(42, 42));
        JPanel identite = new JPanel();
        identite.setOpaque(false);
        identite.setLayout(new BoxLayout(identite, BoxLayout.Y_AXIS));
        JLabel pseudo = new JLabel("@" + ami.getPseudo());
        pseudo.setFont(new Font("SansSerif", Font.BOLD, 12));
        pseudo.setForeground(TEXTE);
        JLabel nom = new JLabel(ami.getPrenom() + " " + ami.getNom());
        nom.setFont(new Font("SansSerif", Font.PLAIN, 10));
        nom.setForeground(GRIS);
        identite.add(pseudo);
        identite.add(Box.createVerticalStrut(4));
        identite.add(nom);
        JPanel haut = new JPanel(new BorderLayout(8, 0));
        haut.setOpaque(false);
        haut.add(avatar, BorderLayout.WEST);
        haut.add(identite, BorderLayout.CENTER);
        JButton retirer = boutonStyle("Retirer", new Color(245, 245, 245), TEXTE);
        retirer.addActionListener(e -> supprimerAmi(ami));
        carte.add(haut, BorderLayout.CENTER);
        carte.add(retirer, BorderLayout.SOUTH);
        return carte;
    }

    private void afficherSuggestions() {
        listeSuggestions.removeAll();
        Utilisateur moi = session.getCourant();
        if (moi == null) {
            ajouterMessageVide(listeSuggestions, "Connecte-toi pour voir les suggestions.");
        } else {
            ListeSimple<Utilisateur> suggestions = reseau.suggestionsAmis(moi.getId());
            int compte = 0;
            for (Utilisateur suggestion : suggestions) {
                JPanel ligne = new JPanel(new BorderLayout(6, 5));
                ligne.setOpaque(false);
                ligne.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
                JLabel pseudo = new JLabel("@" + suggestion.getPseudo());
                pseudo.setFont(new Font("SansSerif", Font.BOLD, 12));
                pseudo.setForeground(TEXTE);
                JButton suivre = boutonStyle("Ajouter", new Color(235, 245, 255), BLEU);
                suivre.addActionListener(e -> {
                    try {
                        reseau.ajouterAmi(moi.getId(), suggestion.getId());
                        rafraichir();
                    } catch (IllegalArgumentException ex) { erreur(ex.getMessage()); }
                });
                ligne.add(pseudo, BorderLayout.CENTER);
                ligne.add(suivre, BorderLayout.SOUTH);
                listeSuggestions.add(ligne);
                listeSuggestions.add(new javax.swing.JSeparator());
                compte++;
            }
            if (compte == 0) ajouterMessageVide(listeSuggestions, "Pas de nouvelle suggestion pour le moment.");
        }
        listeSuggestions.revalidate();
        listeSuggestions.repaint();
    }

    private void ajouterAmi() {
        Utilisateur moi = moi();
        if (moi == null) return;
        String pseudo = JOptionPane.showInputDialog(this, "Saisis le pseudo de la personne à ajouter :", "Ajouter un ami", JOptionPane.PLAIN_MESSAGE);
        if (pseudo == null || pseudo.trim().isEmpty()) return;
        if (pseudo.trim().startsWith("@")) pseudo = pseudo.trim().substring(1);
        Utilisateur cible = reseau.rechercherParPseudo(pseudo.trim());
        if (cible == null) { erreur("Aucun utilisateur avec ce pseudo."); return; }
        try {
            reseau.ajouterAmi(moi.getId(), cible.getId());
            rafraichir();
            info("@" + cible.getPseudo() + " a été ajouté à tes amis.");
        } catch (IllegalArgumentException ex) { erreur(ex.getMessage()); }
    }

    private void supprimerAmi(Utilisateur ami) {
        int choix = JOptionPane.showConfirmDialog(this, "Retirer @" + ami.getPseudo() + " de tes amis ?",
                "Confirmer", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        Utilisateur moi = moi();
        if (moi == null) return;
        try {
            reseau.supprimerAmi(moi.getId(), ami.getId());
            rafraichir();
        } catch (IllegalArgumentException ex) { erreur(ex.getMessage()); }
    }

    private JButton boutonStyle(String texte, Color fond, Color couleurTexte) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 11));
        bouton.setForeground(couleurTexte);
        bouton.setBackground(fond);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(7, 11, 7, 11)));
        bouton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return bouton;
    }

    private void ajouterMessageVide(JPanel panneau, String message) {
        JLabel vide = new JLabel("  " + message);
        vide.setFont(new Font("SansSerif", Font.PLAIN, 11));
        vide.setForeground(GRIS);
        vide.setBorder(BorderFactory.createEmptyBorder(12, 3, 12, 3));
        panneau.add(vide);
    }

    private String initiales(Utilisateur u) {
        String p = u.getPrenom() == null || u.getPrenom().isEmpty() ? "" : u.getPrenom().substring(0, 1);
        String n = u.getNom() == null || u.getNom().isEmpty() ? "" : u.getNom().substring(0, 1);
        String resultat = (p + n).toUpperCase();
        return resultat.isEmpty() ? "U" : resultat;
    }
}
