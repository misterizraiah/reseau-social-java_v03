package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import structures.ListeSimple;

/**
 * Page de profil inspirée d'Instagram : identité, statistiques et publications.
 */
public class PanneauProfil extends PanneauBase {
    private static final Color FOND = new Color(250, 250, 250);
    private static final Color BLANC = Color.WHITE;
    private static final Color TEXTE = new Color(38, 38, 38);
    private static final Color GRIS = new Color(125, 125, 125);
    private static final Color BLEU = new Color(0, 149, 246);
    private static final Color BORDURE = new Color(230, 230, 230);

    private final JPanel publications = new JPanel();
    private final JLabel avatar = new JLabel("?", SwingConstants.CENTER);
    private final JLabel nom = new JLabel("Profil");
    private final JLabel pseudo = new JLabel(" ");
    private final JLabel biographie = new JLabel(" ");
    private final JLabel statistiques = new JLabel(" ");
    private final JLabel dateInscription = new JLabel(" ");
    private final JButton modifier = new JButton("Modifier le profil");
    private int idProfilAffiche = -1;

    public PanneauProfil(ReseauSocial reseau, Session session) {
        super(reseau, session);
        setLayout(new BorderLayout(0, 14));
        setBackground(FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel entetePage = new JPanel(new BorderLayout());
        entetePage.setOpaque(false);
        JLabel titrePage = new JLabel("Profil");
        titrePage.setFont(new Font("SansSerif", Font.BOLD, 25));
        titrePage.setForeground(TEXTE);
        JButton voirMonProfil = boutonStyle("Mon profil", new Color(235, 245, 255), BLEU);
        voirMonProfil.addActionListener(e -> {
            Utilisateur courant = moi();
            if (courant != null)
                afficherProfil(courant);
        });
        entetePage.add(titrePage, BorderLayout.WEST);
        entetePage.add(voirMonProfil, BorderLayout.EAST);
        add(entetePage, BorderLayout.NORTH);

        JPanel contenu = new JPanel(new BorderLayout(0, 16));
        contenu.setOpaque(false);
        JPanel carteProfil = new JPanel(new BorderLayout(22, 8));
        carteProfil.setBackground(BLANC);
        carteProfil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(22, 24, 22, 24)));

        avatar.setOpaque(true);
        avatar.setBackground(new Color(235, 242, 250));
        avatar.setForeground(new Color(55, 95, 145));
        avatar.setFont(new Font("SansSerif", Font.BOLD, 30));
        avatar.setPreferredSize(new Dimension(112, 112));
        carteProfil.add(avatar, BorderLayout.WEST);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JPanel ligneHaut = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ligneHaut.setOpaque(false);
        pseudo.setFont(new Font("SansSerif", Font.PLAIN, 21));
        pseudo.setForeground(TEXTE);
        modifier.setFont(new Font("SansSerif", Font.BOLD, 11));
        modifier.setFocusPainted(false);
        modifier.addActionListener(e -> modifierProfil());
        ligneHaut.add(pseudo);
        ligneHaut.add(modifier);
        nom.setFont(new Font("SansSerif", Font.BOLD, 14));
        nom.setForeground(TEXTE);
        statistiques.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statistiques.setForeground(TEXTE);
        biographie.setFont(new Font("SansSerif", Font.PLAIN, 12));
        biographie.setForeground(TEXTE);
        dateInscription.setFont(new Font("SansSerif", Font.PLAIN, 11));
        dateInscription.setForeground(GRIS);
        details.add(ligneHaut);
        details.add(Box.createVerticalStrut(12));
        details.add(nom);
        details.add(Box.createVerticalStrut(10));
        details.add(statistiques);
        details.add(Box.createVerticalStrut(10));
        details.add(biographie);
        details.add(Box.createVerticalStrut(8));
        details.add(dateInscription);
        carteProfil.add(details, BorderLayout.CENTER);
        contenu.add(carteProfil, BorderLayout.NORTH);

        JPanel panneauPublications = new JPanel(new BorderLayout(0, 10));
        panneauPublications.setBackground(BLANC);
        panneauPublications.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(15, 16, 15, 16)));
        JLabel titrePublications = new JLabel("PUBLICATIONS");
        titrePublications.setFont(new Font("SansSerif", Font.BOLD, 12));
        titrePublications.setForeground(GRIS);
        publications.setBackground(BLANC);
        publications.setLayout(new GridLayout(0, 2, 12, 12));
        JScrollPane defilement = new JScrollPane(publications);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.getViewport().setBackground(BLANC);
        defilement.getVerticalScrollBar().setUnitIncrement(14);
        panneauPublications.add(titrePublications, BorderLayout.NORTH);
        panneauPublications.add(defilement, BorderLayout.CENTER);
        contenu.add(panneauPublications, BorderLayout.CENTER);
        add(contenu, BorderLayout.CENTER);
        rafraichir();
    }

    @Override
    public void rafraichir() {
        Utilisateur courant = session.getCourant();
        if (courant == null) {
            idProfilAffiche = -1;
            pseudo.setText("Non connecté");
            nom.setText("Connecte-toi pour consulter ton profil.");
            avatar.setText("?");
            statistiques.setText("");
            biographie.setText("");
            dateInscription.setText("");
            modifier.setVisible(false);
            afficherPublications(null);
            return;
        }
        if (idProfilAffiche == -1 || reseau.rechercherParId(idProfilAffiche) == null) {
            afficherProfil(courant);
        } else {
            Utilisateur affiche = reseau.rechercherParId(idProfilAffiche);
            if (affiche.getId() == courant.getId())
                afficherProfil(courant);
            else
                afficherProfil(affiche);
        }
    }

    private void afficherProfil(Utilisateur utilisateur) {
        if (utilisateur == null)
            return;
        idProfilAffiche = utilisateur.getId();
        avatar.setText(initiales(utilisateur));
        pseudo.setText("@" + utilisateur.getPseudo());
        nom.setText(utilisateur.getPrenom() + " " + utilisateur.getNom());
        statistiques.setText(reseau.compterPublications(utilisateur.getId()) + " publications     "
                + reseau.nombreAmis(utilisateur.getId()) + " amis");
        String bio = utilisateur.getBiographie();
        biographie.setText(bio == null || bio.trim().isEmpty() ? "Aucune biographie pour le moment." : bio);
        dateInscription.setText("Membre depuis le "
                + utilisateur.getDateInscription().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        boolean estMonProfil = session.getCourant() != null
                && session.getCourant().getId() == utilisateur.getId();
        modifier.setVisible(estMonProfil);
        afficherPublications(utilisateur);
    }

    private void afficherPublications(Utilisateur utilisateur) {
        publications.removeAll();
        if (utilisateur == null) {
            ajouterMessageVide("Connecte-toi pour afficher tes publications.");
        } else {
            ListeSimple<Publication> liste = reseau.publicationsDe(utilisateur.getId());
            for (Publication publication : liste) {
                publications.add(creerCartePublication(publication));
            }
            if (liste.estVide())
                ajouterMessageVide("Aucune publication pour le moment.");
        }
        publications.revalidate();
        publications.repaint();
    }

    private JPanel creerCartePublication(Publication publication) {
        JPanel carte = new JPanel(new BorderLayout(0, 10));
        carte.setBackground(new Color(250, 250, 250));
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(13, 13, 13, 13)));
        JLabel date = new JLabel(publication.getDatePublication().format(ReseauSocial.FORMAT_DATE));
        date.setFont(new Font("SansSerif", Font.PLAIN, 10));
        date.setForeground(GRIS);
        JTextArea texte = new JTextArea(publication.getContenu());
        texte.setFont(new Font("SansSerif", Font.PLAIN, 13));
        texte.setForeground(TEXTE);
        texte.setLineWrap(true);
        texte.setWrapStyleWord(true);
        texte.setEditable(false);
        texte.setOpaque(false);
        JLabel likes = new JLabel("♥ " + publication.getNbJaime() + " J'aime");
        likes.setFont(new Font("SansSerif", Font.BOLD, 11));
        likes.setForeground(new Color(220, 60, 90));
        carte.add(date, BorderLayout.NORTH);
        carte.add(texte, BorderLayout.CENTER);
        carte.add(likes, BorderLayout.SOUTH);
        carte.setPreferredSize(new Dimension(250, 145));
        return carte;
    }

    private void modifierProfil() {
        Utilisateur courant = moi();
        if (courant == null || courant.getId() != idProfilAffiche)
            return;
        String[] champs = FormulaireUtilisateur.afficher(this, "Modifier mon profil", courant);
        if (champs == null)
            return;
        try {
            reseau.modifierProfil(courant.getId(), champs[0], champs[1], champs[2],
                    champs[3], champs[4], champs[5]);
            afficherProfil(courant);
            info("Ton profil a été mis à jour.");
        } catch (IllegalArgumentException ex) {
            erreur(ex.getMessage());
        }
    }

    private void ajouterMessageVide(String message) {
        JLabel vide = new JLabel(message, SwingConstants.CENTER);
        vide.setForeground(GRIS);
        vide.setFont(new Font("SansSerif", Font.PLAIN, 12));
        publications.add(vide);
    }

    private String initiales(Utilisateur utilisateur) {
        String p = utilisateur.getPrenom() == null || utilisateur.getPrenom().isEmpty()
                ? ""
                : utilisateur.getPrenom().substring(0, 1);
        String n = utilisateur.getNom() == null || utilisateur.getNom().isEmpty()
                ? ""
                : utilisateur.getNom().substring(0, 1);
        String resultat = (p + n).toUpperCase();
        return resultat.isEmpty() ? "?" : resultat;
    }

    private JButton boutonStyle(String texte, Color fond, Color couleurTexte) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 11));
        bouton.setForeground(couleurTexte);
        bouton.setBackground(fond);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        bouton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return bouton;
    }
}
