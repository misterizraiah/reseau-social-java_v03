package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Box;
import javax.swing.BoxLayout;
import modeles.Message;
import modeles.Utilisateur;
import services.ReseauSocial;
import structures.ListeSimple;

/** Interface de messagerie inspirée d'Instagram Direct. */
public class PanneauMessages extends PanneauBase {
    private static final Color FOND = new Color(250, 250, 250);
    private static final Color BLANC = Color.WHITE;
    private static final Color TEXTE = new Color(38, 38, 38);
    private static final Color GRIS = new Color(125, 125, 125);
    private static final Color BLEU = new Color(0, 149, 246);
    private static final Color BORDURE = new Color(230, 230, 230);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JPanel contacts = new JPanel();
    private final JPanel conversation = new JPanel();
    private final JLabel titreConversation = new JLabel("Sélectionne une conversation");
    private final JLabel sousTitre = new JLabel("Tes messages privés apparaîtront ici");
    private final JLabel statut = new JLabel(" ");
    private final JTextField saisieMessage = new JTextField();
    private Utilisateur destinataireSelectionne;

    public PanneauMessages(ReseauSocial reseau, Session session) {
        super(reseau, session);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JLabel titre = new JLabel("Messages");
        titre.setFont(new Font("SansSerif", Font.BOLD, 25));
        titre.setForeground(TEXTE);
        JLabel description = new JLabel("Échange des messages privés avec les membres de MiniReseau");
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(GRIS);
        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.add(titre);
        textes.add(Box.createVerticalStrut(5));
        textes.add(description);
        JButton traiter = boutonStyle("Traiter le prochain message", BLEU, BLANC);
        traiter.addActionListener(e -> traiterProchain());
        entete.add(textes, BorderLayout.CENTER);
        entete.add(traiter, BorderLayout.EAST);
        entete.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(entete, BorderLayout.NORTH);

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(BLANC);
        principal.setBorder(BorderFactory.createLineBorder(BORDURE));

        JPanel panneauContacts = new JPanel(new BorderLayout());
        panneauContacts.setBackground(BLANC);
        panneauContacts.setPreferredSize(new Dimension(235, 0));
        panneauContacts.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDURE));
        JLabel titreContacts = new JLabel("  Conversations");
        titreContacts.setFont(new Font("SansSerif", Font.BOLD, 15));
        titreContacts.setForeground(TEXTE);
        titreContacts.setBorder(BorderFactory.createEmptyBorder(17, 8, 14, 8));
        contacts.setBackground(BLANC);
        contacts.setLayout(new BoxLayout(contacts, BoxLayout.Y_AXIS));
        panneauContacts.add(titreContacts, BorderLayout.NORTH);
        panneauContacts.add(new JScrollPane(contacts), BorderLayout.CENTER);

        JPanel zoneDiscussion = new JPanel(new BorderLayout());
        zoneDiscussion.setBackground(BLANC);
        JPanel enteteDiscussion = new JPanel(new BorderLayout());
        enteteDiscussion.setBackground(BLANC);
        enteteDiscussion.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDURE));
        titreConversation.setFont(new Font("SansSerif", Font.BOLD, 15));
        titreConversation.setForeground(TEXTE);
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sousTitre.setForeground(GRIS);
        JPanel identite = new JPanel();
        identite.setOpaque(false);
        identite.setLayout(new BoxLayout(identite, BoxLayout.Y_AXIS));
        identite.add(titreConversation);
        identite.add(Box.createVerticalStrut(4));
        identite.add(sousTitre);
        identite.setBorder(BorderFactory.createEmptyBorder(13, 16, 13, 10));
        enteteDiscussion.add(identite, BorderLayout.CENTER);
        zoneDiscussion.add(enteteDiscussion, BorderLayout.NORTH);

        conversation.setBackground(FOND);
        conversation.setLayout(new BoxLayout(conversation, BoxLayout.Y_AXIS));
        JScrollPane defilement = new JScrollPane(conversation);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.getVerticalScrollBar().setUnitIncrement(16);
        zoneDiscussion.add(defilement, BorderLayout.CENTER);

        JPanel bas = new JPanel(new BorderLayout(8, 5));
        bas.setBackground(BLANC);
        bas.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        saisieMessage.setFont(new Font("SansSerif", Font.PLAIN, 13));
        saisieMessage.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JButton envoyer = boutonStyle("Envoyer", BLEU, BLANC);
        envoyer.addActionListener(e -> envoyer());
        saisieMessage.addActionListener(e -> envoyer());
        bas.add(saisieMessage, BorderLayout.CENTER);
        bas.add(envoyer, BorderLayout.EAST);
        statut.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statut.setForeground(GRIS);
        bas.add(statut, BorderLayout.SOUTH);
        zoneDiscussion.add(bas, BorderLayout.SOUTH);

        principal.add(panneauContacts, BorderLayout.WEST);
        principal.add(zoneDiscussion, BorderLayout.CENTER);
        add(principal, BorderLayout.CENTER);
        rafraichir();
    }

    @Override
    public void rafraichir() {
        contacts.removeAll();
        Utilisateur moi = session.getCourant();
        if (moi == null) {
            destinataireSelectionne = null;
            titreConversation.setText("Connecte-toi pour commencer");
            sousTitre.setText("Tes conversations seront affichées ici");
            afficherEtat("Connecte-toi pour accéder à tes messages privés.");
            contacts.revalidate();
            contacts.repaint();
            return;
        }
        for (Utilisateur u : reseau.listerUtilisateurs()) {
            if (u.getId() == moi.getId()) continue;
            JButton contact = new JButton("  ◉   @" + u.getPseudo());
            contact.setHorizontalAlignment(SwingConstants.LEFT);
            contact.setFont(new Font("SansSerif", Font.PLAIN, 13));
            contact.setForeground(TEXTE);
            contact.setBackground(BLANC);
            contact.setFocusPainted(false);
            contact.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDURE));
            contact.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
            contact.addActionListener(e -> selectionner(u));
            contacts.add(contact);
        }
        if (destinataireSelectionne != null) {
            Utilisateur actuel = reseau.rechercherParId(destinataireSelectionne.getId());
            destinataireSelectionne = actuel;
        }
        if (destinataireSelectionne != null) afficherConversation();
        else afficherEtat("Choisis un utilisateur dans la liste pour ouvrir une conversation.");
        contacts.revalidate();
        contacts.repaint();
    }

    private void selectionner(Utilisateur utilisateur) {
        destinataireSelectionne = utilisateur;
        afficherConversation();
    }

    private void afficherConversation() {
        Utilisateur moi = moiSilencieux();
        if (moi == null || destinataireSelectionne == null) return;
        titreConversation.setText("@" + destinataireSelectionne.getPseudo());
        sousTitre.setText("Conversation privée");
        conversation.removeAll();
        ListeSimple<Message> messages = new ListeSimple<>();
        for (Message m : moi.getMessagesRecus()) {
            if (m.getExpediteurId() == destinataireSelectionne.getId()) {
                if (!m.isLu()) reseau.marquerCommeLu(moi.getId(), m.getId());
                messages.ajouterTrie(m, Comparator.comparing(Message::getDateEnvoi));
            }
        }
        for (Message m : moi.getMessagesTraites()) {
            if (m.getExpediteurId() == destinataireSelectionne.getId()) {
                messages.ajouterTrie(m, Comparator.comparing(Message::getDateEnvoi));
            }
        }
        for (Message m : moi.getMessagesEnvoyes()) {
            if (m.getDestinataireId() == destinataireSelectionne.getId()) {
                messages.ajouterTrie(m, Comparator.comparing(Message::getDateEnvoi));
            }
        }
        int nombre = messages.taille();
        for (Message m : messages) {
            ajouterBulle(m, m.getExpediteurId() == moi.getId());
        }
        if (nombre == 0) {
            JLabel vide = new JLabel("Aucun message pour le moment. Écris le premier !");
            vide.setForeground(GRIS);
            vide.setBorder(BorderFactory.createEmptyBorder(25, 18, 25, 18));
            conversation.add(vide);
        }
        statut.setText("Messages affichés : " + nombre + "  •  Les messages reçus sont marqués comme lus à l'ouverture.");
        conversation.revalidate();
        conversation.repaint();
    }

    private void ajouterBulle(Message message, boolean envoye) {
        JPanel ligne = new JPanel(new FlowLayout(envoye ? FlowLayout.RIGHT : FlowLayout.LEFT, 12, 5));
        ligne.setOpaque(false);
        JPanel bulle = new JPanel(new BorderLayout(4, 5));
        bulle.setBackground(envoye ? new Color(225, 241, 255) : BLANC);
        bulle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE), BorderFactory.createEmptyBorder(9, 12, 8, 12)));
        JTextArea contenu = new JTextArea(message.getContenu());
        contenu.setEditable(false);
        contenu.setLineWrap(true);
        contenu.setWrapStyleWord(true);
        contenu.setOpaque(false);
        contenu.setForeground(TEXTE);
        contenu.setFont(new Font("SansSerif", Font.PLAIN, 13));
        contenu.setColumns(Math.min(34, Math.max(12, message.getContenu().length())));
        JLabel details = new JLabel(message.getDateEnvoi().format(FORMAT)
                + "  •  #" + message.getId() + (message.isLu() ? "  •  Lu" : "  •  Non lu"));
        details.setFont(new Font("SansSerif", Font.PLAIN, 10));
        details.setForeground(GRIS);
        bulle.add(contenu, BorderLayout.CENTER);
        bulle.add(details, BorderLayout.SOUTH);
        ligne.add(bulle);
        ligne.setAlignmentX(LEFT_ALIGNMENT);
        conversation.add(ligne);
    }

    private void envoyer() {
        Utilisateur moi = moi();
        if (moi == null || destinataireSelectionne == null) {
            if (moi != null) erreur("Sélectionne d'abord un destinataire.");
            return;
        }
        String texte = saisieMessage.getText().trim();
        if (texte.isEmpty()) {
            erreur("Écris un message avant de l'envoyer.");
            return;
        }
        reseau.envoyerMessage(moi.getId(), destinataireSelectionne.getId(), texte);
        saisieMessage.setText("");
        afficherConversation();
    }

    private void traiterProchain() {
        Utilisateur moi = moi();
        if (moi == null) return;
        Message message = reseau.traiterProchainMessage(moi.getId());
        if (message == null) {
            statut.setText("Aucun message en attente dans la file.");
        } else {
            statut.setText("Message #" + message.getId() + " traité et marqué comme lu. "
                    + moi.getMessagesRecus().taille() + " message(s) restant(s).");
        }
        if (destinataireSelectionne != null) afficherConversation();
    }

    private void afficherEtat(String message) {
        conversation.removeAll();
        JLabel label = new JLabel(message);
        label.setForeground(GRIS);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setBorder(BorderFactory.createEmptyBorder(30, 24, 30, 24));
        conversation.add(label);
        conversation.revalidate();
        conversation.repaint();
        statut.setText(" ");
    }

    private Utilisateur moiSilencieux() {
        return session.getCourant();
    }

    private JButton boutonStyle(String texte, Color fond, Color couleur) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 12));
        bouton.setForeground(couleur);
        bouton.setBackground(fond);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        bouton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return bouton;
    }
}
