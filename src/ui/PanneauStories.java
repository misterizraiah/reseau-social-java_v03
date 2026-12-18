package ui;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JTextArea;
import modeles.Story;
import modeles.Utilisateur;
import services.ReseauSocial;
import structures.ListeCirculaire;

/** Interface des stories avec navigation circulaire et expiration apres 24 heures. */
public class PanneauStories extends PanneauBase {
    private static final Color FOND = new Color(250, 250, 250);
    private static final Color BLANC = Color.WHITE;
    private static final Color TEXTE = new Color(38, 38, 38);
    private static final Color GRIS = new Color(120, 120, 120);
    private static final Color VIOLET = new Color(139, 92, 246);
    private static final Color BORDURE = new Color(230, 230, 230);
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy • HH:mm");

    private final JPanel contenu = new JPanel(new BorderLayout(0, 16));
    private final JLabel titre = new JLabel("Stories");
    private final JLabel sousTitre = new JLabel("Des moments qui restent visibles pendant 24 heures");
    private final JLabel proprietaireLabel = new JLabel("Aucune story sélectionnée");
    private final JLabel progression = new JLabel(" ");
    private final JTextArea texteStory = new JTextArea();
    private Utilisateur proprietaire;

    public PanneauStories(ReseauSocial reseau, Session session) {
        super(reseau, session);
        setLayout(new BorderLayout());
        setBackground(FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        titre.setFont(new Font("SansSerif", Font.BOLD, 25));
        titre.setForeground(TEXTE);
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(GRIS);

        JPanel titres = new JPanel();
        titres.setOpaque(false);
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.add(titre);
        titres.add(Box.createVerticalStrut(5));
        titres.add(sousTitre);

        JButton publier = boutonStyle("＋  Publier une story", VIOLET, BLANC);
        publier.addActionListener(e -> publier());
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(titres, BorderLayout.WEST);
        entete.add(publier, BorderLayout.EAST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 9, 0));
        actions.setOpaque(false);
        JButton mesStories = boutonStyle("Mes stories", new Color(240, 235, 255), VIOLET);
        JButton autre = boutonStyle("Voir un profil", new Color(240, 243, 248), TEXTE);
        JButton precedente = boutonStyle("← Précédente", new Color(240, 243, 248), TEXTE);
        JButton suivante = boutonStyle("Suivante →", VIOLET, BLANC);
        JButton supprimer = boutonStyle("Supprimer", new Color(255, 238, 238), new Color(190, 45, 45));
        mesStories.addActionListener(e -> consulterMesStories());
        autre.addActionListener(e -> consulterAutre());
        precedente.addActionListener(e -> naviguer(false));
        suivante.addActionListener(e -> naviguer(true));
        supprimer.addActionListener(e -> supprimerCourante());
        actions.add(mesStories);
        actions.add(autre);
        actions.add(precedente);
        actions.add(suivante);
        actions.add(supprimer);

        JPanel carte = new JPanel(new BorderLayout(0, 16));
        carte.setBackground(BLANC);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(22, 24, 22, 24)));
        carte.setPreferredSize(new Dimension(600, 390));

        proprietaireLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        proprietaireLabel.setForeground(TEXTE);
        progression.setFont(new Font("SansSerif", Font.PLAIN, 12));
        progression.setForeground(GRIS);

        texteStory.setEditable(false);
        texteStory.setLineWrap(true);
        texteStory.setWrapStyleWord(true);
        texteStory.setOpaque(false);
        texteStory.setForeground(TEXTE);
        texteStory.setFont(new Font("SansSerif", Font.PLAIN, 22));
        texteStory.setFocusable(false);

        JPanel hautCarte = new JPanel(new BorderLayout());
        hautCarte.setOpaque(false);
        hautCarte.add(proprietaireLabel, BorderLayout.WEST);
        hautCarte.add(progression, BorderLayout.EAST);
        carte.add(hautCarte, BorderLayout.NORTH);
        carte.add(texteStory, BorderLayout.CENTER);

        contenu.setOpaque(false);
        contenu.add(entete, BorderLayout.NORTH);
        contenu.add(carte, BorderLayout.CENTER);
        contenu.add(actions, BorderLayout.SOUTH);
        add(contenu, BorderLayout.CENTER);
        afficherVide("Connecte-toi puis sélectionne « Mes stories » ou consulte le profil d'un utilisateur.");
    }

    @Override
    public void rafraichir() {
        proprietaire = null;
        afficherVide(session.getCourant() == null
                ? "Bienvenue sur MiniReseau ! Connecte-toi pour publier et consulter des stories."
                : "Sélectionne « Mes stories » pour commencer.");
    }

    private JButton boutonStyle(String texte, Color fond, Color couleur) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 12));
        bouton.setForeground(couleur);
        bouton.setBackground(fond);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fond.equals(BLANC) ? VIOLET : fond),
                BorderFactory.createEmptyBorder(10, 13, 10, 13)));
        bouton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return bouton;
    }

    private void publier() {
        Utilisateur moi = moi();
        if (moi == null) return;
        String texte = saisie("Que veux-tu partager dans ta story ?");
        if (texte == null) return;
        reseau.publierStory(moi.getId(), texte);
        ouvrir(moi);
    }

    private void consulterMesStories() {
        Utilisateur moi = moi();
        if (moi != null) ouvrir(moi);
    }

    private void consulterAutre() {
        Utilisateur utilisateur = saisieUtilisateur("Pseudo de l'utilisateur à consulter :");
        if (utilisateur != null) ouvrir(utilisateur);
    }

    private void ouvrir(Utilisateur utilisateur) {
        reseau.supprimerStoriesExpirees(utilisateur.getId());
        proprietaire = utilisateur;
        afficherCourante();
    }

    private ListeCirculaire<Story> stories() {
        return proprietaire == null ? null : proprietaire.getStories();
    }

    private void naviguer(boolean avant) {
        ListeCirculaire<Story> liste = stories();
        if (liste == null || liste.estVide()) {
            afficherVide("Aucune story à parcourir. Sélectionne d'abord un profil.");
            return;
        }
        if (avant) liste.suivant(); else liste.precedent();
        afficherCourante();
    }

    private void afficherCourante() {
        ListeCirculaire<Story> liste = stories();
        if (liste == null || liste.estVide()) {
            afficherVide(proprietaire == null ? "Aucun profil sélectionné."
                    : "@" + proprietaire.getPseudo() + " n'a pas de story disponible.");
            return;
        }
        Story story = liste.courant();
        proprietaireLabel.setText("◉  @" + proprietaire.getPseudo());
        texteStory.setText(story.getTexte());
        texteStory.setCaretPosition(0);
        progression.setText("Story #" + story.getId() + "  •  " + liste.taille() + " disponible(s)");
        sousTitre.setText("Publié le " + story.getDatePublication().format(FORMAT_DATE)
                + "  •  Expire après 24 heures");
    }

    private void afficherVide(String message) {
        proprietaireLabel.setText("Stories MiniReseau");
        progression.setText(" ");
        texteStory.setText(message);
        texteStory.setCaretPosition(0);
        sousTitre.setText("Des moments qui restent visibles pendant 24 heures");
    }

    private void supprimerCourante() {
        Utilisateur moi = moi();
        if (moi == null) return;
        if (proprietaire == null || proprietaire.getId() != moi.getId()
                || stories() == null || stories().estVide()) {
            JOptionPane.showMessageDialog(this, "Consulte d'abord tes stories pour en supprimer une.",
                    "Suppression impossible", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Story courante = stories().courant();
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer la story #" + courante.getId() + " ?",
                "Confirmer la suppression", JOptionPane.YES_NO_OPTION);
        if (choix == JOptionPane.YES_OPTION) {
            reseau.supprimerStory(moi.getId(), courante.getId());
            proprietaire = moi;
            afficherCourante();
        }
    }
}
