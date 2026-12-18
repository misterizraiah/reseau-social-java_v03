//Gestion des fonctionnalités du RS
package services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import modeles.Message;
import modeles.Publication;
import modeles.Story;
import modeles.Utilisateur;
import structures.ArbreBinaire;
import structures.Graphe;
import structures.ListeDouble;
import structures.ListeSimple;

/** Cœur de l'application : orchestre les structures de données du mini-réseau social. */
public class ReseauSocial {

    public static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Plus récent d'abord ; à date égale, identifiant le plus grand d'abord. */
    private static final Comparator<Publication> PLUS_RECENT_D_ABORD = (a, b) -> {
        int c = b.getDatePublication().compareTo(a.getDatePublication());
        return c != 0 ? c : Integer.compare(b.getId(), a.getId());
    };

    // Arbre binaire de recherche : index des utilisateurs par identifiant
    private final ArbreBinaire<Utilisateur> utilisateurs =
            new ArbreBinaire<>((a, b) -> Integer.compare(a.getId(), b.getId()));
    // Graphe non orienté : sommets = identifiants, arêtes = amitiés
    private final Graphe<Integer> amities = new Graphe<>();

    private int prochainIdUtilisateur = 1;
    private int prochainIdPublication = 1;
    private int prochainIdMessage = 1;
    private int prochainIdStory = 1;

    // ===================== 2.1 Gestion des utilisateurs =====================

    public Utilisateur inscrire(String nom, String prenom, String pseudo, String email,
                                String motDePasse, String biographie) {
        verifierChamps(nom, prenom, pseudo, email, motDePasse);
        if (rechercherParPseudo(pseudo) != null) {
            throw new IllegalArgumentException("Ce pseudo est déjà utilisé.");
        }
        Utilisateur u = new Utilisateur(prochainIdUtilisateur++, nom.trim(), prenom.trim(), pseudo.trim(),
                email.trim(), motDePasse, LocalDate.now(), biographie == null ? "" : biographie.trim());
        utilisateurs.inserer(u);
        amities.ajouterSommet(u.getId());
        return u;
    }

    public void modifierProfil(int id, String nom, String prenom, String pseudo, String email,
                               String motDePasse, String biographie) {
        Utilisateur u = exiger(id);
        verifierChamps(nom, prenom, pseudo, email, motDePasse);
        Utilisateur autre = rechercherParPseudo(pseudo);
        if (autre != null && autre.getId() != id) {
            throw new IllegalArgumentException("Ce pseudo est déjà utilisé.");
        }
        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setPseudo(pseudo.trim());
        u.setEmail(email.trim());
        u.setMotDePasse(motDePasse);
        u.setBiographie(biographie == null ? "" : biographie.trim());
    }

    public void supprimerCompte(int id) {
        exiger(id);
        utilisateurs.supprimer(Utilisateur.sonde(id));
        amities.supprimerSommet(id);
    }

    public Utilisateur rechercherParId(int id) {
        return utilisateurs.rechercher(Utilisateur.sonde(id));
    }

    public Utilisateur rechercherParPseudo(String pseudo) {
        if (pseudo == null) {
            return null;
        }
        String p = pseudo.trim();
        return utilisateurs.rechercherSi(u -> u.getPseudo().equalsIgnoreCase(p));
    }

    public Utilisateur connexion(String pseudo, String motDePasse) {
        Utilisateur u = rechercherParPseudo(pseudo);
        if (u == null || !u.getMotDePasse().equals(motDePasse)) {
            throw new IllegalArgumentException("Pseudo ou mot de passe incorrect.");
        }
        return u;
    }

    /** Liste des utilisateurs dans l'ordre croissant des identifiants (parcours infixe). */
    public ListeSimple<Utilisateur> listerUtilisateurs() {
        ListeSimple<Utilisateur> l = new ListeSimple<>();
        utilisateurs.parcoursInfixe(l::ajouter);
        return l;
    }

    public ListeSimple<Utilisateur> parcoursInfixe() {
        return listerUtilisateurs();
    }

    public ListeSimple<Utilisateur> parcoursPrefixe() {
        ListeSimple<Utilisateur> l = new ListeSimple<>();
        utilisateurs.parcoursPrefixe(l::ajouter);
        return l;
    }

    public ListeSimple<Utilisateur> parcoursPostfixe() {
        ListeSimple<Utilisateur> l = new ListeSimple<>();
        utilisateurs.parcoursPostfixe(l::ajouter);
        return l;
    }

    public int nombreUtilisateurs() {
        return utilisateurs.taille();
    }

    private void verifierChamps(String nom, String prenom, String pseudo, String email, String mdp) {
        if (vide(nom) || vide(prenom) || vide(pseudo) || vide(email) || vide(mdp)) {
            throw new IllegalArgumentException("Nom, prénom, pseudo, email et mot de passe sont obligatoires.");
        }
        if (!email.contains("@") || email.trim().startsWith("@") || email.trim().endsWith("@")) {
            throw new IllegalArgumentException("Adresse email invalide.");
        }
        if (pseudo.trim().contains(" ")) {
            throw new IllegalArgumentException("Le pseudo ne doit pas contenir d'espace.");
        }
    }

    private boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Utilisateur exiger(int id) {
        Utilisateur u = rechercherParId(id);
        if (u == null) {
            throw new IllegalArgumentException("Utilisateur introuvable (id " + id + ").");
        }
        return u;
    }

    // ===================== 2.2 Gestion des publications =====================

    public Publication creerPublication(int auteurId, String contenu) {
        Utilisateur u = exiger(auteurId);
        if (vide(contenu)) {
            throw new IllegalArgumentException("Le contenu de la publication est vide.");
        }
        Publication p = new Publication(prochainIdPublication++, contenu.trim(), LocalDateTime.now(), auteurId);
        u.getPublications().ajouter(p);
        return p;
    }

    /** Version utilisée pour les données de démonstration (date imposée). */
    public Publication creerPublication(int auteurId, String contenu, LocalDateTime date) {
        Utilisateur u = exiger(auteurId);
        Publication p = new Publication(prochainIdPublication++, contenu.trim(), date, auteurId);
        u.getPublications().ajouter(p);
        return p;
    }

    public void modifierPublication(int auteurId, int publicationId, String contenu) {
        Publication p = exigerPublicationDe(auteurId, publicationId);
        if (vide(contenu)) {
            throw new IllegalArgumentException("Le contenu de la publication est vide.");
        }
        p.setContenu(contenu.trim());
    }

    public void supprimerPublication(int auteurId, int publicationId) {
        exigerPublicationDe(auteurId, publicationId);
        exiger(auteurId).getPublications().supprimer(p -> p.getId() == publicationId);
    }

    private Publication exigerPublicationDe(int auteurId, int publicationId) {
        Publication p = exiger(auteurId).getPublications().rechercher(x -> x.getId() == publicationId);
        if (p == null) {
            throw new IllegalArgumentException("Publication #" + publicationId + " introuvable parmi vos publications.");
        }
        return p;
    }

    public ListeSimple<Publication> publicationsDe(int utilisateurId) {
        return exiger(utilisateurId).getPublications();
    }

    public int compterPublications(int utilisateurId) {
        return exiger(utilisateurId).getPublications().taille();
    }

    /** Recherche une publication par identifiant dans tout le réseau. */
    public Publication rechercherPublication(int publicationId) {
        for (Utilisateur u : listerUtilisateurs()) {
            Publication p = u.getPublications().rechercher(x -> x.getId() == publicationId);
            if (p != null) {
                return p;
            }
        }
        return null;
    }

    /** Les {@code n} publications les plus récentes de tout le réseau. */
    public ListeSimple<Publication> publicationsRecentes(int n) {
        ListeSimple<Publication> toutes = new ListeSimple<>();
        for (Utilisateur u : listerUtilisateurs()) {
            for (Publication p : u.getPublications()) {
                toutes.ajouterTrie(p, PLUS_RECENT_D_ABORD);
            }
        }
        ListeSimple<Publication> resultat = new ListeSimple<>();
        int i = 0;
        for (Publication p : toutes) {
            if (i++ >= n) {
                break;
            }
            resultat.ajouter(p);
        }
        return resultat;
    }

    public void aimer(int utilisateurId, int publicationId) {
        exiger(utilisateurId);
        Publication p = rechercherPublication(publicationId);
        if (p == null) {
            throw new IllegalArgumentException("Publication #" + publicationId + " introuvable.");
        }
        if (!p.aimer(utilisateurId)) {
            throw new IllegalArgumentException("Vous aimez déjà cette publication.");
        }
    }

    public void retirerJaime(int utilisateurId, int publicationId) {
        exiger(utilisateurId);
        Publication p = rechercherPublication(publicationId);
        if (p == null) {
            throw new IllegalArgumentException("Publication #" + publicationId + " introuvable.");
        }
        if (!p.retirerJaime(utilisateurId)) {
            throw new IllegalArgumentException("Vous n'aviez pas aimé cette publication.");
        }
    }

    // ===================== 2.3 Fil d'actualité =====================

    /** Construit le fil (liste doublement chaînée) des publications des amis, plus récentes d'abord. */
    public ListeDouble<Publication> construireFil(int utilisateurId) {
        exiger(utilisateurId);
        ListeDouble<Publication> fil = new ListeDouble<>();
        for (Integer amiId : amities.voisins(utilisateurId)) {
            Utilisateur ami = rechercherParId(amiId);
            if (ami == null) {
                continue;
            }
            for (Publication p : ami.getPublications()) {
                fil.ajouterTrie(p, PLUS_RECENT_D_ABORD);
            }
        }
        fil.allerAuDebut();
        return fil;
    }

    /** Ajoute au fil une publication d'un ami, à sa place chronologique. */
    public void ajouterAuFil(int utilisateurId, ListeDouble<Publication> fil, int publicationId) {
        Publication p = rechercherPublication(publicationId);
        if (p == null) {
            throw new IllegalArgumentException("Publication #" + publicationId + " introuvable.");
        }
        if (!amities.sontAdjacents(utilisateurId, p.getAuteurId())) {
            throw new IllegalArgumentException("Cette publication n'appartient pas à l'un de vos amis.");
        }
        if (fil.rechercher(x -> x.getId() == publicationId) != null) {
            throw new IllegalArgumentException("Cette publication est déjà dans le fil.");
        }
        fil.ajouterTrie(p, PLUS_RECENT_D_ABORD);
        fil.rechercher(x -> x.getId() == publicationId);
    }

    // ===================== 2.4 Gestion des stories =====================

    public Story publierStory(int utilisateurId, String texte) {
        return publierStory(utilisateurId, texte, LocalDateTime.now());
    }

    public Story publierStory(int utilisateurId, String texte, LocalDateTime date) {
        Utilisateur u = exiger(utilisateurId);
        if (vide(texte)) {
            throw new IllegalArgumentException("Le texte de la story est vide.");
        }
        Story s = new Story(prochainIdStory++, texte.trim(), date, utilisateurId);
        u.getStories().ajouter(s);
        return s;
    }

    public void supprimerStory(int utilisateurId, int storyId) {
        Utilisateur u = exiger(utilisateurId);
        if (!u.getStories().supprimer(s -> s.getId() == storyId)) {
            throw new IllegalArgumentException("Story #" + storyId + " introuvable.");
        }
    }

    /** Supprime les stories de plus de 24 h ; retourne leur nombre. */
    public int supprimerStoriesExpirees(int utilisateurId) {
        Utilisateur u = exiger(utilisateurId);
        LocalDateTime maintenant = LocalDateTime.now();
        int n = 0;
        while (u.getStories().supprimer(s -> s.estExpiree(maintenant))) {
            n++;
        }
        return n;
    }

    // ===================== 2.5 Gestion des messages =====================

    public Message envoyerMessage(int expediteurId, int destinataireId, String contenu) {
        Utilisateur exp = exiger(expediteurId);
        Utilisateur dest = exiger(destinataireId);
        if (vide(contenu)) {
            throw new IllegalArgumentException("Le message est vide.");
        }
        Message m = new Message(prochainIdMessage++, expediteurId, destinataireId, contenu.trim(), LocalDateTime.now());
        dest.getMessagesRecus().enfiler(m);
        exp.getMessagesEnvoyes().ajouter(m);
        return m;
    }

    public void marquerCommeLu(int utilisateurId, int messageId) {
        Utilisateur u = exiger(utilisateurId);
        Message m = u.getMessagesRecus().rechercher(x -> x.getId() == messageId);
        if (m == null) {
            m = u.getMessagesTraites().rechercher(x -> x.getId() == messageId);
        }
        if (m == null) {
            throw new IllegalArgumentException("Message #" + messageId + " introuvable dans vos messages reçus.");
        }
        m.setLu(true);
    }

    /** Défile le plus ancien message reçu, le marque comme lu et le range dans les messages traités. */
    public Message traiterProchainMessage(int utilisateurId) {
        Utilisateur u = exiger(utilisateurId);
        Message m = u.getMessagesRecus().defiler();
        if (m != null) {
            m.setLu(true);
            u.getMessagesTraites().ajouter(m);
        }
        return m;
    }

    // ===================== 2.6 Historique de navigation =====================

    public Utilisateur consulterProfil(int visiteurId, int profilId) {
        Utilisateur visiteur = exiger(visiteurId);
        Utilisateur profil = exiger(profilId);
        visiteur.getHistorique().empiler(profilId);
        return profil;
    }

    /** Revient au profil précédemment consulté (dépile le courant, retourne le nouveau sommet). */
    public Utilisateur retourProfilPrecedent(int visiteurId) {
        Utilisateur visiteur = exiger(visiteurId);
        if (visiteur.getHistorique().taille() < 2) {
            return null;
        }
        visiteur.getHistorique().depiler();
        return rechercherParId(visiteur.getHistorique().sommet());
    }

    // ===================== 2.7 Relations sociales =====================

    public void ajouterAmi(int a, int b) {
        exiger(a);
        exiger(b);
        if (a == b) {
            throw new IllegalArgumentException("Un utilisateur ne peut pas être son propre ami.");
        }
        if (!amities.ajouterArete(a, b)) {
            throw new IllegalArgumentException("Ces utilisateurs sont déjà amis.");
        }
    }

    public void supprimerAmi(int a, int b) {
        exiger(a);
        exiger(b);
        if (!amities.supprimerArete(a, b)) {
            throw new IllegalArgumentException("Ces utilisateurs ne sont pas amis.");
        }
    }

    public ListeSimple<Utilisateur> amisDe(int id) {
        exiger(id);
        return versUtilisateurs(amities.voisins(id));
    }

    public boolean sontAmis(int a, int b) {
        exiger(a);
        exiger(b);
        return amities.sontAdjacents(a, b);
    }

    public int nombreAmis(int id) {
        exiger(id);
        return amities.degre(id);
    }

    public ListeSimple<Utilisateur> amisCommuns(int a, int b) {
        exiger(a);
        exiger(b);
        return versUtilisateurs(amities.voisinsCommuns(a, b));
    }

    public ListeSimple<Utilisateur> suggestionsAmis(int id) {
        exiger(id);
        return versUtilisateurs(amities.suggestions(id));
    }

    public ListeSimple<Utilisateur> parcoursLargeur(int depart) {
        exiger(depart);
        return versUtilisateurs(amities.parcoursLargeur(depart));
    }

    public ListeSimple<Utilisateur> parcoursProfondeur(int depart) {
        exiger(depart);
        return versUtilisateurs(amities.parcoursProfondeur(depart));
    }

    private ListeSimple<Utilisateur> versUtilisateurs(ListeSimple<Integer> ids) {
        ListeSimple<Utilisateur> l = new ListeSimple<>();
        for (Integer i : ids) {
            Utilisateur u = rechercherParId(i);
            if (u != null) {
                l.ajouter(u);
            }
        }
        return l;
    }

    // ===================== Descriptions textuelles =====================

    public String pseudoDe(int id) {
        Utilisateur u = rechercherParId(id);
        return u == null ? "(compte supprimé)" : "@" + u.getPseudo();
    }

    public String decrire(Publication p) {
        return "[Publication #" + p.getId() + "] " + pseudoDe(p.getAuteurId()) + " - "
                + p.getDatePublication().format(FORMAT_DATE) + "\n    " + p.getContenu()
                + "\n    J'aime : " + p.getNbJaime();
    }

    public String decrire(Story s) {
        return "[Story #" + s.getId() + "] " + pseudoDe(s.getAuteurId()) + " - "
                + s.getDatePublication().format(FORMAT_DATE) + "\n    " + s.getTexte();
    }

    public String decrire(Message m) {
        return "[Message #" + m.getId() + "] de " + pseudoDe(m.getExpediteurId()) + " à "
                + pseudoDe(m.getDestinataireId()) + " - " + m.getDateEnvoi().format(FORMAT_DATE)
                + (m.isLu() ? " (lu)" : " (non lu)") + "\n    " + m.getContenu();
    }

    public String decrireDetail(Utilisateur u) {
        return "Id : " + u.getId() + "\nNom : " + u.getNom() + "\nPrénom : " + u.getPrenom()
                + "\nPseudo : @" + u.getPseudo() + "\nEmail : " + u.getEmail()
                + "\nInscrit le : " + u.getDateInscription() + "\nBiographie : " + u.getBiographie();
    }

    // ===================== Données de démonstration =====================

    public void chargerDemonstration() {
        if (rechercherParPseudo("alice") != null) {
            return;
        }
        Utilisateur alice = inscrire("Rakoto", "Alice", "alice", "alice@mail.mg", "1234", "Étudiante en informatique.");
        Utilisateur bob = inscrire("Rabe", "Bob", "bob", "bob@mail.mg", "1234", "Fan de Java.");
        Utilisateur clara = inscrire("Randria", "Clara", "clara", "clara@mail.mg", "1234", "Passionnée de photo.");
        Utilisateur david = inscrire("Andry", "David", "david", "david@mail.mg", "1234", "Musicien.");
        Utilisateur emma = inscrire("Hery", "Emma", "emma", "emma@mail.mg", "1234", "Voyageuse.");
        ajouterAmi(alice.getId(), bob.getId());
        ajouterAmi(bob.getId(), clara.getId());
        ajouterAmi(bob.getId(), david.getId());
        ajouterAmi(clara.getId(), emma.getId());
        ajouterAmi(alice.getId(), david.getId());
        LocalDateTime now = LocalDateTime.now();
        creerPublication(bob.getId(), "Les arbres binaires de recherche, c'est génial !", now.minusHours(5));
        creerPublication(david.getId(), "Nouvelle chanson en préparation.", now.minusHours(3));
        creerPublication(clara.getId(), "Coucher de soleil sur Antananarivo.", now.minusHours(1));
        creerPublication(alice.getId(), "Premier jour de projet Java !", now.minusMinutes(20));
        publierStory(bob.getId(), "Révisions de structures de données.", now.minusHours(2));
        publierStory(bob.getId(), "Café et code.", now.minusHours(1));
        publierStory(bob.getId(), "Ancienne story (expirée).", now.minusHours(30));
        envoyerMessage(bob.getId(), alice.getId(), "Salut Alice, tu as fini le projet ?");
        envoyerMessage(david.getId(), alice.getId(), "On se retrouve demain à l'ESMIA ?");
    }
}
