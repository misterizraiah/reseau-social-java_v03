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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import modeles.Publication;
import modeles.Utilisateur;
import services.ReseauSocial;
import structures.ListeDouble;

/** Fil d'actualité présenté sous forme de cartes, avec les données du réseau social. */
public class PanneauFil extends PanneauBase {
    private static final Color FOND = new Color(250, 250, 250);
    private static final Color BLANC = Color.WHITE;
    private static final Color TEXTE = new Color(38, 38, 38);
    private static final Color GRIS = new Color(120, 120, 120);
    private static final Color BLEU = new Color(0, 149, 246);
    private static final Color BORDURE = new Color(230, 230, 230);
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy • HH:mm");

    private ListeDouble<Publication> fil = new ListeDouble<>();
    private final JPanel listePublications = new JPanel();
    private final JLabel titre = new JLabel("Fil d'actualité");
    private final JLabel sousTitre = new JLabel("Les dernières publications de tes amis");

    public PanneauFil(ReseauSocial reseau, Session session) {
        super(reseau, session);
        setLayout(new BorderLayout());
        setBackground(FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel entete = new JPanel(new BorderLayout(8, 8));
        entete.setOpaque(false);
        titre.setFont(new Font("SansSerif", Font.BOLD, 23));
        titre.setForeground(TEXTE);
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(GRIS);
        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.add(titre);
        textes.add(Box.createVerticalStrut(4));
        textes.add(sousTitre);
        JButton actualiser = boutonStyle("↻  Actualiser", BLEU, BLANC);
        actualiser.addActionListener(e -> charger());
        entete.add(textes, BorderLayout.WEST);
        entete.add(actualiser, BorderLayout.EAST);
        entete.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        listePublications.setBackground(FOND);
        listePublications.setLayout(new BoxLayout(listePublications, BoxLayout.Y_AXIS));
        JScrollPane defilement = new JScrollPane(listePublications);
        defilement.setBorder(null);
        defilement.getViewport().setBackground(FOND);
        defilement.getVerticalScrollBar().setUnitIncrement(18);

        add(entete, BorderLayout.NORTH);
        add(defilement, BorderLayout.CENTER);
        afficherMessage("Connecte-toi puis actualise ton fil pour voir les publications de tes amis.");
    }

    @Override
    public void rafraichir() {
        charger();
    }

    private void charger() {
        Utilisateur moi = session.getCourant();
        if (moi == null) {
            fil = new ListeDouble<>();
            afficherMessage("Bienvenue sur MiniReseau !\nConnecte-toi pour découvrir les publications de tes amis.");
            return;
        }
        fil = reseau.construireFil(moi.getId());
        listePublications.removeAll();
        if (fil.estVide()) {
            afficherMessage("Ton fil est encore vide.\nAjoute des amis et leurs publications apparaîtront ici.");
            return;
        }
        fil.parcoursAvant(publication -> {
            listePublications.add(creerCarte(publication, moi));
            listePublications.add(Box.createVerticalStrut(16));
        });
        listePublications.revalidate();
        listePublications.repaint();
    }

    private JPanel creerCarte(Publication publication, Utilisateur moi) {
        JPanel carte = new JPanel(new BorderLayout(0, 12));
        carte.setBackground(BLANC);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(16, 18, 14, 18)));
        carte.setMaximumSize(new Dimension(680, Integer.MAX_VALUE));
        carte.setAlignmentX(LEFT_ALIGNMENT);

        JPanel auteur = new JPanel(new BorderLayout(10, 3));
        auteur.setOpaque(false);
        JLabel avatar = new JLabel(initiale(reseau.pseudoDe(publication.getAuteurId())));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(42, 42));
        avatar.setOpaque(true);
        avatar.setBackground(new Color(235, 240, 250));
        avatar.setForeground(BLEU);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 17));
        avatar.setBorder(BorderFactory.createLineBorder(new Color(220, 230, 245), 1, true));

        JPanel infos = new JPanel();
        infos.setOpaque(false);
        infos.setLayout(new BoxLayout(infos, BoxLayout.Y_AXIS));
        JLabel pseudo = new JLabel(reseau.pseudoDe(publication.getAuteurId()));
        pseudo.setFont(new Font("SansSerif", Font.BOLD, 14));
        pseudo.setForeground(TEXTE);
        JLabel date = new JLabel(publication.getDatePublication().format(FORMAT_DATE));
        date.setFont(new Font("SansSerif", Font.PLAIN, 11));
        date.setForeground(GRIS);
        infos.add(pseudo);
        infos.add(Box.createVerticalStrut(4));
        infos.add(date);
        auteur.add(avatar, BorderLayout.WEST);
        auteur.add(infos, BorderLayout.CENTER);

        JTextArea contenu = new JTextArea(publication.getContenu());
        contenu.setEditable(false);
        contenu.setFocusable(false);
        contenu.setLineWrap(true);
        contenu.setWrapStyleWord(true);
        contenu.setFont(new Font("SansSerif", Font.PLAIN, 14));
        contenu.setForeground(TEXTE);
        contenu.setBackground(BLANC);
        contenu.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel compteur = new JLabel(publication.getNbJaime() + " J'aime");
        compteur.setFont(new Font("SansSerif", Font.BOLD, 12));
        compteur.setForeground(TEXTE);

        JButton aimer = boutonStyle(publication.estAimePar(moi.getId()) ? "♥  J'aime" : "♡  J'aime",
                BLANC, publication.estAimePar(moi.getId()) ? new Color(220, 45, 90) : TEXTE);
        aimer.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 12));
        aimer.addActionListener(e -> {
            try {
                if (publication.estAimePar(moi.getId())) {
                    reseau.retirerJaime(moi.getId(), publication.getId());
                } else {
                    reseau.aimer(moi.getId(), publication.getId());
                }
                charger();
            } catch (IllegalArgumentException ex) {
                erreur(ex.getMessage());
            }
        });
        JButton identifiant = boutonStyle("Publication #" + publication.getId(), BLANC, GRIS);
        identifiant.setEnabled(false);
        identifiant.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 0));
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        boutons.setOpaque(false);
        boutons.add(aimer);
        boutons.add(identifiant);
        actions.add(new javax.swing.JSeparator(), BorderLayout.NORTH);
        actions.add(boutons, BorderLayout.CENTER);
        actions.add(compteur, BorderLayout.SOUTH);

        carte.add(auteur, BorderLayout.NORTH);
        carte.add(contenu, BorderLayout.CENTER);
        carte.add(actions, BorderLayout.SOUTH);
        return carte;
    }

    private JButton boutonStyle(String texte, Color fond, Color couleur) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 12));
        bouton.setForeground(couleur);
        bouton.setBackground(fond);
        bouton.setFocusPainted(false);
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        return bouton;
    }

    private String initiale(String pseudo) {
        String valeur = pseudo == null ? "?" : pseudo.replace("@", "").trim();
        return valeur.isEmpty() ? "?" : valeur.substring(0, 1).toUpperCase();
    }

    private void afficherMessage(String message) {
        listePublications.removeAll();
        JPanel vide = new JPanel(new BorderLayout());
        vide.setBackground(BLANC);
        vide.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(35, 25, 35, 25)));
        JLabel texte = new JLabel("<html><div style='text-align:center; width:360px;'>" +
                message.replace("\n", "<br>") + "</div></html>");
        texte.setHorizontalAlignment(SwingConstants.CENTER);
        texte.setForeground(GRIS);
        texte.setFont(new Font("SansSerif", Font.PLAIN, 14));
        vide.add(texte, BorderLayout.CENTER);
        vide.setMaximumSize(new Dimension(680, 150));
        vide.setAlignmentX(LEFT_ALIGNMENT);
        listePublications.add(vide);
        listePublications.revalidate();
        listePublications.repaint();
    }
}
