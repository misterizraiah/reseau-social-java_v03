package tests;

import modeles.*;
import services.ReseauSocial;
import structures.*;

/** Tests console simples de la logique (sans interface). Lancer : java -cp out tests.TestsLogique */
public class TestsLogique {
    static int ok = 0, ko = 0;

    static void verifier(String nom, boolean condition) {
        if (condition) { ok++; } else { ko++; System.out.println("ECHEC : " + nom); }
    }

    static String ids(ListeSimple<Utilisateur> l) {
        StringBuilder sb = new StringBuilder();
        for (Utilisateur u : l) sb.append(u.getId()).append(' ');
        return sb.toString().trim();
    }

    public static void main(String[] args) {
        // Pile / File
        Pile<Integer> p = new Pile<>();
        p.empiler(1); p.empiler(2);
        verifier("pile sommet", p.sommet() == 2 && p.depiler() == 2 && p.depiler() == 1 && p.estVide() && p.depiler() == null);
        File<String> f = new File<>();
        f.enfiler("a"); f.enfiler("b");
        verifier("file fifo", f.premier().equals("a") && f.defiler().equals("a") && f.defiler().equals("b") && f.estVide());

        // Listes
        ListeDouble<Integer> ld = new ListeDouble<>();
        for (int i = 1; i <= 4; i++) ld.ajouterFin(i);
        verifier("double nav", ld.courant() == 1 && ld.suivant() == 2 && ld.precedent() == 1 && ld.precedent() == null);
        ld.allerALaFin();
        verifier("double fin", ld.courant() == 4 && ld.suivant() == null);
        ld.supprimer(x -> x == 4);
        verifier("double suppr courant", ld.courant() == 3 && ld.taille() == 3);
        ListeCirculaire<Integer> lc = new ListeCirculaire<>();
        lc.ajouter(1); lc.ajouter(2); lc.ajouter(3);
        verifier("circ tour", lc.suivant() == 2 && lc.suivant() == 3 && lc.suivant() == 1 && lc.precedent() == 3);
        lc.supprimer(x -> x == 3);
        verifier("circ suppr", lc.taille() == 2 && lc.courant() == 1 && lc.precedent() == 2);
        lc.supprimer(x -> x == 1); lc.supprimer(x -> x == 2);
        verifier("circ vide", lc.estVide() && lc.courant() == null);

        // ABR
        ArbreBinaire<Integer> abr = new ArbreBinaire<>(Integer::compare);
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) abr.inserer(v);
        ListeSimple<Integer> in = new ListeSimple<>(), pre = new ListeSimple<>(), post = new ListeSimple<>();
        abr.parcoursInfixe(in::ajouter); abr.parcoursPrefixe(pre::ajouter); abr.parcoursPostfixe(post::ajouter);
        verifier("abr infixe", in.obtenir(0) == 20 && in.obtenir(6) == 80);
        verifier("abr prefixe", pre.obtenir(0) == 50 && pre.obtenir(1) == 30);
        verifier("abr postfixe", post.obtenir(6) == 50);
        abr.supprimer(50); abr.supprimer(20); abr.supprimer(999);
        ListeSimple<Integer> in2 = new ListeSimple<>();
        abr.parcoursInfixe(in2::ajouter);
        verifier("abr suppression", abr.taille() == 5 && in2.obtenir(0) == 30 && in2.obtenir(3) == 70 && abr.rechercher(50) == null);
        verifier("abr doublon", !abr.inserer(30));

        // Réseau
        ReseauSocial r = new ReseauSocial();
        r.chargerDemonstration();
        verifier("5 utilisateurs", r.nombreUtilisateurs() == 5);
        verifier("infixe croissant", ids(r.listerUtilisateurs()).equals("1 2 3 4 5"));
        verifier("pseudo", r.rechercherParPseudo("CLARA").getId() == 3);
        verifier("doublon pseudo", lance(() -> r.inscrire("a", "b", "alice", "x@y", "1", "")));
        verifier("amis alice", ids(r.amisDe(1)).equals("2 4"));
        verifier("sont amis", r.sontAmis(2, 3) && !r.sontAmis(1, 3));
        verifier("degre bob", r.nombreAmis(2) == 3);
        verifier("amis communs alice/clara", ids(r.amisCommuns(1, 3)).equals("2"));
        verifier("suggestions alice", ids(r.suggestionsAmis(1)).equals("3"));
        verifier("suggestions bob", ids(r.suggestionsAmis(2)).equals("5"));
        verifier("bfs alice", ids(r.parcoursLargeur(1)).equals("1 2 4 3 5"));
        verifier("dfs alice", ids(r.parcoursProfondeur(1)).equals("1 2 3 5 4"));
        verifier("fil alice", r.construireFil(1).taille() == 2 && r.construireFil(1).courant().getAuteurId() == 4);
        verifier("recentes", r.publicationsRecentes(2).taille() == 2 && r.publicationsRecentes(1).obtenir(0).getAuteurId() == 1);
        r.aimer(1, 1);
        verifier("jaime", r.rechercherPublication(1).getNbJaime() == 1 && lance(() -> r.aimer(1, 1)));
        r.retirerJaime(1, 1);
        verifier("retrait jaime", r.rechercherPublication(1).getNbJaime() == 0);
        verifier("stories expirees", r.supprimerStoriesExpirees(2) == 1 && r.rechercherParId(2).getStories().taille() == 2);
        Message m = r.traiterProchainMessage(1);
        verifier("file messages", m.getExpediteurId() == 2 && m.isLu() && r.rechercherParId(1).getMessagesRecus().taille() == 1);
        r.consulterProfil(1, 2); r.consulterProfil(1, 3);
        verifier("historique retour", r.retourProfilPrecedent(1).getId() == 2 && r.retourProfilPrecedent(1) == null);
        r.supprimerCompte(2);
        verifier("suppression compte", r.nombreUtilisateurs() == 4 && r.rechercherParId(2) == null && ids(r.amisDe(1)).equals("4"));
        r.supprimerPublication(1, 4);
        verifier("suppr publication", r.compterPublications(1) == 0);

        System.out.println(ok + " tests réussis, " + ko + " échecs.");
    }

    static boolean lance(Runnable action) {
        try { action.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }
}
