package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import services.ReseauSocial;

/** Fenêtre principale avec une navigation inspirée d'Instagram. */
public class FenetrePrincipale extends JFrame {
    private static final Color FOND = new Color(250, 250, 250);
    private static final Color BLANC = Color.WHITE;
    private static final Color TEXTE = new Color(38, 38, 38);
    private static final Color GRIS = new Color(115, 115, 115);
    private static final Color BLEU = new Color(0, 149, 246);
    private static final Color BORDURE = new Color(230, 230, 230);

    private final ReseauSocial reseau = new ReseauSocial();
    private final Session session = new Session();
    private final CardLayout cartes = new CardLayout();
    private final JPanel zonePages = new JPanel(cartes);
    private final JLabel titrePage = new JLabel("Accueil");
    private final JLabel statutConnexion = new JLabel("Non connecté");
    private final JLabel profilPseudo = new JLabel("Connecte-toi pour commencer");
    private final JButton boutonConnexion = new JButton("Connexion");
    private final JButton boutonDeconnexion = new JButton("Déconnexion");

    private final PanneauUtilisateurs pageUtilisateurs = new PanneauUtilisateurs(reseau, session);
    private final PanneauPublications pagePublications = new PanneauPublications(reseau, session);
    private final PanneauFil pageFil = new PanneauFil(reseau, session);
    private final PanneauStories pageStories = new PanneauStories(reseau, session);
    private final PanneauMessages pageMessages = new PanneauMessages(reseau, session);
    private final PanneauHistorique pageHistorique = new PanneauHistorique(reseau, session);
    private final PanneauAmis pageAmis = new PanneauAmis(reseau, session);

    public FenetrePrincipale() {
        super("MiniReseau");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1360, 820);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(FOND);
        setLayout(new BorderLayout());

        ajouterPages();
        add(creerNavigation(), BorderLayout.WEST);
        add(creerContenu(), BorderLayout.CENTER);
        add(creerPanneauDroit(), BorderLayout.EAST);

        for (Component page : new Component[]{pageUtilisateurs, pagePublications, pageFil,
                pageStories, pageMessages, pageHistorique, pageAmis}) {
            page.addPropertyChangeListener("session", e -> actualiserEtat());
        }

        boutonConnexion.addActionListener(e -> seConnecter());
        boutonDeconnexion.addActionListener(e -> {
            session.setCourant(null);
            actualiserEtat();
        });

        afficherPage("Accueil", "fil");
        actualiserEtat();
    }

    private void ajouterPages() {
        zonePages.setBackground(FOND);
        zonePages.add(pageFil, "fil");
        zonePages.add(pageUtilisateurs, "utilisateurs");
        zonePages.add(pagePublications, "publications");
        zonePages.add(pageStories, "stories");
        zonePages.add(pageMessages, "messages");
        zonePages.add(pageHistorique, "historique");
        zonePages.add(pageAmis, "amis");
    }

    private JPanel creerNavigation() {
        JPanel navigation = new JPanel(new BorderLayout());
        navigation.setBackground(BLANC);
        navigation.setPreferredSize(new Dimension(238, 0));
        navigation.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDURE));

        JPanel haut = new JPanel(new BorderLayout());
        haut.setBackground(BLANC);
        haut.setBorder(BorderFactory.createEmptyBorder(30, 24, 28, 18));
        JLabel logo = new JLabel("MiniReseau");
        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        logo.setForeground(TEXTE);
        haut.add(logo, BorderLayout.CENTER);
        navigation.add(haut, BorderLayout.NORTH);

        JPanel liens = new JPanel(new GridBagLayout());
        liens.setBackground(BLANC);
        liens.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        ajouterLien(liens, c, "⌂", "Accueil", "fil");
        ajouterLien(liens, c, "⌕", "Recherche / utilisateurs", "utilisateurs");
        ajouterLien(liens, c, "＋", "Publications", "publications");
        ajouterLien(liens, c, "◉", "Stories", "stories");
        ajouterLien(liens, c, "✉", "Messages", "messages");
        ajouterLien(liens, c, "♡", "Amis", "amis");
        ajouterLien(liens, c, "◷", "Historique", "historique");
        c.weighty = 1;
        liens.add(new JPanel() {{ setOpaque(false); }}, c);
        navigation.add(liens, BorderLayout.CENTER);

        JLabel pied = new JLabel("  Projet Java • L2 SIO");
        pied.setForeground(GRIS);
        pied.setFont(new Font("SansSerif", Font.PLAIN, 11));
        pied.setBorder(BorderFactory.createEmptyBorder(15, 12, 22, 12));
        navigation.add(pied, BorderLayout.SOUTH);
        return navigation;
    }

    private void ajouterLien(JPanel parent, GridBagConstraints c, String symbole,
                             String texte, String page) {
        JButton lien = new JButton("  " + symbole + "     " + texte);
        lien.setHorizontalAlignment(SwingConstants.LEFT);
        lien.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lien.setForeground(TEXTE);
        lien.setBackground(BLANC);
        lien.setFocusPainted(false);
        lien.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 8));
        lien.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        lien.addActionListener(e -> afficherPage(texte, page));
        lien.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { lien.setBackground(new Color(245, 245, 245)); }
            @Override public void mouseExited(MouseEvent e) { lien.setBackground(BLANC); }
        });
        c.gridy++;
        parent.add(lien, c);
    }

    private JPanel creerContenu() {
        JPanel contenu = new JPanel(new BorderLayout(0, 16));
        contenu.setBackground(FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 28, 24, 28));

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        titrePage.setFont(new Font("SansSerif", Font.BOLD, 23));
        titrePage.setForeground(TEXTE);
        entete.add(titrePage, BorderLayout.WEST);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        statutConnexion.setForeground(GRIS);
        statutConnexion.setFont(new Font("SansSerif", Font.PLAIN, 13));
        boutonConnexion.setForeground(Color.WHITE);
        boutonConnexion.setBackground(BLEU);
        boutonConnexion.setFocusPainted(false);
        boutonConnexion.setBorder(BorderFactory.createEmptyBorder(9, 17, 9, 17));
        boutonDeconnexion.setForeground(TEXTE);
        boutonDeconnexion.setBackground(BLANC);
        boutonDeconnexion.setFocusPainted(false);
        actions.add(statutConnexion);
        actions.add(boutonConnexion);
        actions.add(boutonDeconnexion);
        entete.add(actions, BorderLayout.EAST);

        zonePages.setBorder(BorderFactory.createLineBorder(BORDURE));
        contenu.add(entete, BorderLayout.NORTH);
        contenu.add(zonePages, BorderLayout.CENTER);
        return contenu;
    }

    private JPanel creerPanneauDroit() {
        JPanel droite = new JPanel(new BorderLayout(0, 18));
        droite.setBackground(FOND);
        droite.setPreferredSize(new Dimension(285, 0));
        droite.setBorder(BorderFactory.createEmptyBorder(82, 8, 20, 24));

        JPanel profil = new JPanel(new BorderLayout(10, 4));
        profil.setBackground(FOND);
        JLabel avatar = new JLabel("●");
        avatar.setForeground(new Color(190, 190, 190));
        avatar.setFont(new Font("SansSerif", Font.BOLD, 42));
        profilPseudo.setFont(new Font("SansSerif", Font.BOLD, 13));
        profilPseudo.setForeground(TEXTE);
        JLabel sousTitre = new JLabel("Ton espace MiniReseau");
        sousTitre.setForeground(GRIS);
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel textes = new JPanel(new BorderLayout(0, 5));
        textes.setOpaque(false);
        textes.add(profilPseudo, BorderLayout.NORTH);
        textes.add(sousTitre, BorderLayout.CENTER);
        profil.add(avatar, BorderLayout.WEST);
        profil.add(textes, BorderLayout.CENTER);

        JPanel suggestions = new JPanel(new BorderLayout(0, 12));
        suggestions.setBackground(FOND);
        JLabel titre = new JLabel("Découvrir MiniReseau");
        titre.setFont(new Font("SansSerif", Font.BOLD, 14));
        titre.setForeground(TEXTE);
        JLabel description = new JLabel("Retrouve des utilisateurs, consulte leurs profils et ajoute-les comme amis.");
        description.setForeground(GRIS);
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setVerticalAlignment(SwingConstants.TOP);
        suggestions.add(titre, BorderLayout.NORTH);
        suggestions.add(description, BorderLayout.CENTER);

        JLabel note = new JLabel("Accueil • Amis • Messages • Stories");
        note.setForeground(new Color(160, 160, 160));
        note.setFont(new Font("SansSerif", Font.PLAIN, 10));
        droite.add(profil, BorderLayout.NORTH);
        droite.add(suggestions, BorderLayout.CENTER);
        droite.add(note, BorderLayout.SOUTH);
        return droite;
    }

    private void afficherPage(String titre, String cle) {
        titrePage.setText(titre);
        cartes.show(zonePages, cle);
        Component page = pagePour(cle);
        if (page instanceof PanneauBase) {
            ((PanneauBase) page).rafraichir();
        }
    }

    private Component pagePour(String cle) {
        switch (cle) {
            case "utilisateurs": return pageUtilisateurs;
            case "publications": return pagePublications;
            case "stories": return pageStories;
            case "messages": return pageMessages;
            case "historique": return pageHistorique;
            case "amis": return pageAmis;
            default: return pageFil;
        }
    }

    public void seConnecter() {
        JTextField pseudo = new JTextField(16);
        JPasswordField mdp = new JPasswordField(16);
        Object[] contenu = {"Pseudo :", pseudo, "Mot de passe :", mdp};
        String[] options = {"Se connecter", "S'inscrire", "Annuler"};
        int choix = JOptionPane.showOptionDialog(this, contenu, "Connexion à MiniReseau",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        try {
            if (choix == 0) {
                session.setCourant(reseau.connexion(pseudo.getText(), new String(mdp.getPassword())));
            } else if (choix == 1) {
                String[] f = FormulaireUtilisateur.afficher(this, "Inscription", null);
                if (f != null) {
                    session.setCourant(reseau.inscrire(f[0], f[1], f[2], f[3], f[4], f[5]));
                }
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
        actualiserEtat();
    }

    private void actualiserEtat() {
        if (session.getCourant() == null) {
            statutConnexion.setText("Non connecté");
            profilPseudo.setText("Connecte-toi pour commencer");
            boutonConnexion.setVisible(true);
            boutonDeconnexion.setVisible(false);
        } else {
            statutConnexion.setText("Connecté");
            profilPseudo.setText("@" + session.getCourant().getPseudo());
            boutonConnexion.setVisible(false);
            boutonDeconnexion.setVisible(true);
        }
        Component page = pagePour(titrePage.getText().equals("Accueil") ? "fil" : clePourTitre());
        if (page instanceof PanneauBase) {
            ((PanneauBase) page).rafraichir();
        }
    }

    private String clePourTitre() {
        String titre = titrePage.getText();
        if (titre.equals("Recherche / utilisateurs")) return "utilisateurs";
        if (titre.equals("Publications")) return "publications";
        if (titre.equals("Stories")) return "stories";
        if (titre.equals("Messages")) return "messages";
        if (titre.equals("Amis")) return "amis";
        if (titre.equals("Historique")) return "historique";
        return "fil";
    }
}
