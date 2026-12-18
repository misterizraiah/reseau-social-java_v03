//Gestion des relations entre users
package structures;

/**
 * Graphe non orienté générique, représenté par des listes d'adjacence
 * construites avec ListeSimple. Les valeurs sont comparées avec equals().
 */
public class Graphe<T> {

    private static class Sommet<T> {
        private T valeur;
        private ListeSimple<Sommet<T>> voisins = new ListeSimple<>();
        private boolean marque;

        private Sommet(T valeur) {
            this.valeur = valeur;
        }
    }

    private final ListeSimple<Sommet<T>> sommets = new ListeSimple<>();

    private Sommet<T> trouver(T valeur) {
        return sommets.rechercher(s -> s.valeur.equals(valeur));
    }

    public boolean contient(T valeur) {
        return trouver(valeur) != null;
    }

    public int nombreSommets() {
        return sommets.taille();
    }

    public boolean ajouterSommet(T valeur) {
        if (trouver(valeur) != null) {
            return false;
        }
        sommets.ajouter(new Sommet<>(valeur));
        return true;
    }

    /** Supprime un sommet et toutes les arêtes qui lui sont reliées. */
    public boolean supprimerSommet(T valeur) {
        Sommet<T> s = trouver(valeur);
        if (s == null) {
            return false;
        }
        for (Sommet<T> autre : sommets) {
            autre.voisins.supprimer(v -> v == s);
        }
        sommets.supprimer(x -> x == s);
        return true;
    }

    public boolean ajouterArete(T a, T b) {
        Sommet<T> sa = trouver(a);
        Sommet<T> sb = trouver(b);
        if (sa == null || sb == null || sa == sb) {
            return false;
        }
        if (sa.voisins.contient(v -> v == sb)) {
            return false;
        }
        sa.voisins.ajouter(sb);
        sb.voisins.ajouter(sa);
        return true;
    }

    public boolean supprimerArete(T a, T b) {
        Sommet<T> sa = trouver(a);
        Sommet<T> sb = trouver(b);
        if (sa == null || sb == null) {
            return false;
        }
        boolean r1 = sa.voisins.supprimer(v -> v == sb);
        boolean r2 = sb.voisins.supprimer(v -> v == sa);
        return r1 && r2;
    }

    public boolean sontAdjacents(T a, T b) {
        Sommet<T> sa = trouver(a);
        Sommet<T> sb = trouver(b);
        return sa != null && sb != null && sa.voisins.contient(v -> v == sb);
    }

    /** Degré d'un sommet = nombre de voisins (-1 si le sommet n'existe pas). */
    public int degre(T valeur) {
        Sommet<T> s = trouver(valeur);
        return s == null ? -1 : s.voisins.taille();
    }

    public ListeSimple<T> voisins(T valeur) {
        ListeSimple<T> resultat = new ListeSimple<>();
        Sommet<T> s = trouver(valeur);
        if (s != null) {
            for (Sommet<T> v : s.voisins) {
                resultat.ajouter(v.valeur);
            }
        }
        return resultat;
    }

    private void demarquer() {
        for (Sommet<T> s : sommets) {
            s.marque = false;
        }
    }

    /** Parcours en largeur (BFS) à l'aide de la File maison. */
    public ListeSimple<T> parcoursLargeur(T depart) {
        ListeSimple<T> ordre = new ListeSimple<>();
        Sommet<T> d = trouver(depart);
        if (d == null) {
            return ordre;
        }
        demarquer();
        File<Sommet<T>> file = new File<>();
        d.marque = true;
        file.enfiler(d);
        while (!file.estVide()) {
            Sommet<T> s = file.defiler();
            ordre.ajouter(s.valeur);
            for (Sommet<T> v : s.voisins) {
                if (!v.marque) {
                    v.marque = true;
                    file.enfiler(v);
                }
            }
        }
        return ordre;
    }

    /** Parcours en profondeur (DFS) à l'aide de la Pile maison. */
    public ListeSimple<T> parcoursProfondeur(T depart) {
        ListeSimple<T> ordre = new ListeSimple<>();
        Sommet<T> d = trouver(depart);
        if (d == null) {
            return ordre;
        }
        demarquer();
        Pile<Sommet<T>> pile = new Pile<>();
        pile.empiler(d);
        while (!pile.estVide()) {
            Sommet<T> s = pile.depiler();
            if (s.marque) {
                continue;
            }
            s.marque = true;
            ordre.ajouter(s.valeur);
            // On empile les voisins dans l'ordre inverse pour visiter d'abord le premier voisin
            Pile<Sommet<T>> tampon = new Pile<>();
            for (Sommet<T> v : s.voisins) {
                if (!v.marque) {
                    tampon.empiler(v);
                }
            }
            while (!tampon.estVide()) {
                pile.empiler(tampon.depiler());
            }
        }
        return ordre;
    }

    /** Sommets adjacents à la fois à a et à b. */
    public ListeSimple<T> voisinsCommuns(T a, T b) {
        ListeSimple<T> resultat = new ListeSimple<>();
        Sommet<T> sa = trouver(a);
        Sommet<T> sb = trouver(b);
        if (sa == null || sb == null) {
            return resultat;
        }
        for (Sommet<T> v : sa.voisins) {
            if (v != sb && v != sa && sb.voisins.contient(x -> x == v)) {
                resultat.ajouter(v.valeur);
            }
        }
        return resultat;
    }

    /** Amis des amis, hors l'utilisateur lui-même et hors ses amis actuels. */
    public ListeSimple<T> suggestions(T valeur) {
        ListeSimple<T> resultat = new ListeSimple<>();
        Sommet<T> s = trouver(valeur);
        if (s == null) {
            return resultat;
        }
        for (Sommet<T> ami : s.voisins) {
            for (Sommet<T> amiDeAmi : ami.voisins) {
                if (amiDeAmi == s) {
                    continue;
                }
                if (s.voisins.contient(x -> x == amiDeAmi)) {
                    continue;
                }
                if (resultat.contient(x -> x.equals(amiDeAmi.valeur))) {
                    continue;
                }
                resultat.ajouter(amiDeAmi.valeur);
            }
        }
        return resultat;
    }
}
