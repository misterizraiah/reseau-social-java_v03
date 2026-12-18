package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modeles.Publication;
import modeles.Utilisateur;
import services.ReseauSocial;
import structures.ListeSimple;

/** Gestion des publications avec une présentation inspirée d'Instagram. */
public class PanneauPublications extends PanneauBase {
    private static final Color FOND = new Color(250, 250, 250);
    private static final Color BLANC = Color.WHITE;
    private static final Color TEXTE = new Color(38, 38, 38);
    private static final Color GRIS = new Color(120, 120, 120);
    private static final Color BLEU = new Color(0, 149, 246);
    private static final Color BORDURE = new Color(230, 230, 230);
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy • HH:mm");

    private final JPanel liste = new JPanel();
    private final JLabel compteur = new JLabel("Tes publications");
    private final JTextField recherche = new JTextField(12);

    public PanneauPublications(ReseauSocial reseau, Session session) {
        super(reseau, session);
        setLayout(new BorderLayout(0, 14));
        setBackground(FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel titre = new JLabel("Publications");
        titre.setFont(new Font("SansSerif", Font.BOLD, 24));
        titre.setForeground(TEXTE);
        JLabel sousTitre = new JLabel("Crée, consulte et gère tes publications");
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(GRIS);

        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.add(titre);
        textes.add(Box.createVerticalStrut(4));
        textes.add(sousTitre);

        JButton creer = boutonStyle("＋  Nouvelle publication", BLEU, BLANC);
        creer.addActionListener(e -> creerPublication());
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(textes, BorderLayout.WEST);
        entete.add(creer, BorderLayout.EAST);

        JPanel barre = new JPanel(new BorderLayout(8, 0));
        barre.setOpaque(false);
        compteur.setFont(new Font("SansSerif", Font.BOLD, 15));
        compteur.setForeground(TEXTE);
        recherche.setFont(new Font("SansSerif", Font.PLAIN, 13));
        recherche.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        recherche.setToolTipText("Identifiant d'une publication");
        JButton chercher = boutonStyle("Rechercher #", new Color(240, 243, 248), TEXTE);
        chercher.addActionListener(e -> rechercherPublication());
        barre.add(compteur, BorderLayout.WEST);
        JPanel zoneRecherche = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        zoneRecherche.setOpaque(false);
        zoneRecherche.add(recherche);
        zoneRecherche.add(chercher);
        barre.add(zoneRecherche, BorderLayout.EAST);

        liste.setBackground(FOND);
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        JScrollPane defilement = new JScrollPane(liste);
        defilement.setBorder(null);
        defilement.getViewport().setBackground(FOND);
        defilement.getVerticalScrollBar().setUnitIncrement(18);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(entete, BorderLayout.NORTH);
        haut.add(barre, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        add(defilement, BorderLayout.CENTER);
        charger();
    }

    @Override
    public void rafraichir() {
        charger();
    }

    private void charger() {
        liste.removeAll();
        Utilisateur moi = session.getCourant();
        if (moi == null) {
            compteur.setText("Connecte-toi pour gérer tes publications");
            afficherMessageListe("Bienvenue sur MiniReseau !\nConnecte-toi pour créer et consulter tes publications.");
            return;
        }

        ListeSimple<Publication> publications = reseau.publicationsDe(moi.getId());
        compteur.setText("Tes publications  •  " + publications.taille());
        if (publications.estVide()) {
            afficherMessageListe("Tu n'as pas encore publié.\nClique sur « Nouvelle publication » pour commencer.");
        } else {
            for (Publication p : reseau.publicationsRecentes(100)) {
                if (p.getAuteurId() == moi.getId()) {
                    liste.add(creerCarte(p, moi));
                    liste.add(Box.createVerticalStrut(12));
                }
            }
        }
        liste.revalidate();
        liste.repaint();
    }

    private JPanel creerCarte(Publication p, Utilisateur moi) {
        JPanel carte = new JPanel(new BorderLayout(0, 10));
        carte.setBackground(BLANC);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(15, 17, 13, 17)));
        carte.setMaximumSize(new Dimension(720, Integer.MAX_VALUE));
        carte.setAlignmentX(LEFT_ALIGNMENT);

        JPanel auteur = new JPanel(new BorderLayout(8, 2));
        auteur.setOpaque(false);
        JLabel avatar = new JLabel(initiale(moi.getPseudo()));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(40, 40));
        avatar.setOpaque(true);
        avatar.setBackground(new Color(235, 240, 250));
        avatar.setForeground(BLEU);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel pseudo = new JLabel("@" + moi.getPseudo());
        pseudo.setFont(new Font("SansSerif", Font.BOLD, 14));
        pseudo.setForeground(TEXTE);
        JLabel date = new JLabel(p.getDatePublication().format(FORMAT_DATE) + "  •  Publication #" + p.getId());
        date.setFont(new Font("SansSerif", Font.PLAIN, 11));
        date.setForeground(GRIS);
        JPanel infos = new JPanel();
        infos.setOpaque(false);
        infos.setLayout(new BoxLayout(infos, BoxLayout.Y_AXIS));
        infos.add(pseudo);
        infos.add(Box.createVerticalStrut(3));
        infos.add(date);
        auteur.add(avatar, BorderLayout.WEST);
        auteur.add(infos, BorderLayout.CENTER);

        JTextArea contenu = new JTextArea(p.getContenu());
        contenu.setEditable(false);
        contenu.setLineWrap(true);
        contenu.setWrapStyleWord(true);
        contenu.setFont(new Font("SansSerif", Font.PLAIN, 14));
        contenu.setForeground(TEXTE);
        contenu.setBackground(BLANC);
        contenu.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));

        JLabel jaimes = new JLabel("♥  " + p.getNbJaime() + " J'aime");
        jaimes.setFont(new Font("SansSerif", Font.BOLD, 12));
        jaimes.setForeground(new Color(210, 55, 90));

        JButton modifier = boutonStyle("Modifier", new Color(240, 243, 248), TEXTE);
        modifier.addActionListener(e -> modifierPublication(p));
        JButton supprimer = boutonStyle("Supprimer", new Color(255, 240, 240), new Color(190, 45, 45));
        supprimer.addActionListener(e -> supprimerPublication(p));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        actions.setOpaque(false);
        actions.add(modifier);
        actions.add(supprimer);

        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        pied.add(jaimes, BorderLayout.WEST);
        pied.add(actions, BorderLayout.EAST);

        carte.add(auteur, BorderLayout.NORTH);
        carte.add(contenu, BorderLayout.CENTER);
        carte.add(pied, BorderLayout.SOUTH);
        return carte;
    }

    private void creerPublication() {
        Utilisateur moi = moi();
        if (moi == null) return;
        JTextArea zone = new JTextArea(5, 28);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        zone.setFont(new Font("SansSerif", Font.PLAIN, 14));
        int choix = JOptionPane.showConfirmDialog(this, new JScrollPane(zone),
                "Nouvelle publication", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choix != JOptionPane.OK_OPTION) return;
        String contenu = zone.getText().trim();
        if (contenu.isEmpty()) {
            erreur("Le contenu de la publication ne peut pas être vide.");
            return;
        }
        reseau.creerPublication(moi.getId(), contenu);
        charger();
    }

    private void modifierPublication(Publication p) {
        Utilisateur moi = moi();
        if (moi == null) return;
        JTextArea zone = new JTextArea(p.getContenu(), 5, 28);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        int choix = JOptionPane.showConfirmDialog(this, new JScrollPane(zone),
                "Modifier la publication #" + p.getId(), JOptionPane.OK_CANCEL_OPTION);
        if (choix != JOptionPane.OK_OPTION) return;
        reseau.modifierPublication(moi.getId(), p.getId(), zone.getText());
        charger();
    }

    private void supprimerPublication(Publication p) {
        Utilisateur moi = moi();
        if (moi == null) return;
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer définitivement la publication #" + p.getId() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choix == JOptionPane.YES_OPTION) {
            reseau.supprimerPublication(moi.getId(), p.getId());
            charger();
        }
    }

    private void rechercherPublication() {
        String valeur = recherche.getText().trim();
        if (valeur.isEmpty()) {
            erreur("Saisis l'identifiant d'une publication.");
            return;
        }
        try {
            int id = Integer.parseInt(valeur.replace("#", "").trim());
            Publication p = reseau.rechercherPublication(id);
            if (p == null) {
                info("Publication #" + id + " introuvable.");
            } else {
                info(reseau.decrire(p));
            }
        } catch (NumberFormatException ex) {
            erreur("L'identifiant doit être un nombre entier.");
        }
    }

    private void afficherMessageListe(String message) {
        JLabel vide = new JLabel("<html><div style='text-align:center; width:420px;'>" +
                message.replace("\n", "<br>") + "</div></html>");
        vide.setForeground(GRIS);
        vide.setFont(new Font("SansSerif", Font.PLAIN, 14));
        vide.setBorder(BorderFactory.createEmptyBorder(45, 10, 45, 10));
        vide.setAlignmentX(LEFT_ALIGNMENT);
        liste.add(vide);
        liste.revalidate();
        liste.repaint();
    }

    private JButton boutonStyle(String texte, Color fond, Color couleur) {
        JButton b = new JButton(texte);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setForeground(couleur);
        b.setBackground(fond);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String initiale(String pseudo) {
        return pseudo == null || pseudo.isEmpty() ? "?" : pseudo.substring(0, 1).toUpperCase();
    }
}
