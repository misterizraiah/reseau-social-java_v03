//Organisation of the data for research & opérations
package structures;

import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Arbre binaire de recherche générique, ordonné par un comparateur. */
public class ArbreBinaire<T> {

    private static class Noeud<T> {
        private T valeur;
        private Noeud<T> gauche;
        private Noeud<T> droit;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> racine;
    private int taille;
    private final Comparator<T> comparateur;

    public ArbreBinaire(Comparator<T> comparateur) {
        this.comparateur = comparateur;
    }

    public boolean estVide() {
        return racine == null;
    }

    public int taille() {
        return taille;
    }

    /** Insère une valeur ; retourne false si une valeur équivalente existe déjà. */
    public boolean inserer(T valeur) {
        if (racine == null) {
            racine = new Noeud<>(valeur);
            taille++;
            return true;
        }
        Noeud<T> courant = racine;
        while (true) {
            int c = comparateur.compare(valeur, courant.valeur);
            if (c == 0) {
                return false;
            }
            if (c < 0) {
                if (courant.gauche == null) {
                    courant.gauche = new Noeud<>(valeur);
                    taille++;
                    return true;
                }
                courant = courant.gauche;
            } else {
                if (courant.droit == null) {
                    courant.droit = new Noeud<>(valeur);
                    taille++;
                    return true;
                }
                courant = courant.droit;
            }
        }
    }

    /** Recherche à partir d'une valeur « sonde » (seule la clé de comparaison compte). */
    public T rechercher(T sonde) {
        Noeud<T> courant = racine;
        while (courant != null) {
            int c = comparateur.compare(sonde, courant.valeur);
            if (c == 0) {
                return courant.valeur;
            }
            courant = (c < 0) ? courant.gauche : courant.droit;
        }
        return null;
    }

    /** Recherche séquentielle (parcours infixe) selon un critère quelconque. */
    public T rechercherSi(Predicate<T> critere) {
        return rechercherSi(racine, critere);
    }

    private T rechercherSi(Noeud<T> n, Predicate<T> critere) {
        if (n == null) {
            return null;
        }
        T r = rechercherSi(n.gauche, critere);
        if (r != null) {
            return r;
        }
        if (critere.test(n.valeur)) {
            return n.valeur;
        }
        return rechercherSi(n.droit, critere);
    }

    public boolean supprimer(T sonde) {
        int avant = taille;
        racine = supprimer(racine, sonde);
        return taille < avant;
    }

    private Noeud<T> supprimer(Noeud<T> n, T sonde) {
        if (n == null) {
            return null;
        }
        int c = comparateur.compare(sonde, n.valeur);
        if (c < 0) {
            n.gauche = supprimer(n.gauche, sonde);
        } else if (c > 0) {
            n.droit = supprimer(n.droit, sonde);
        } else {
            if (n.gauche == null) {
                taille--;
                return n.droit;
            }
            if (n.droit == null) {
                taille--;
                return n.gauche;
            }
            // Deux enfants : on remplace par le successeur infixe (minimum du sous-arbre droit)
            Noeud<T> succ = n.droit;
            while (succ.gauche != null) {
                succ = succ.gauche;
            }
            n.valeur = succ.valeur;
            n.droit = supprimer(n.droit, succ.valeur);
        }
        return n;
    }

    public void parcoursInfixe(Consumer<T> action) {
        infixe(racine, action);
    }

    public void parcoursPrefixe(Consumer<T> action) {
        prefixe(racine, action);
    }

    public void parcoursPostfixe(Consumer<T> action) {
        postfixe(racine, action);
    }

    private void infixe(Noeud<T> n, Consumer<T> action) {
        if (n == null) {
            return;
        }
        infixe(n.gauche, action);
        action.accept(n.valeur);
        infixe(n.droit, action);
    }

    private void prefixe(Noeud<T> n, Consumer<T> action) {
        if (n == null) {
            return;
        }
        action.accept(n.valeur);
        prefixe(n.gauche, action);
        prefixe(n.droit, action);
    }

    private void postfixe(Noeud<T> n, Consumer<T> action) {
        if (n == null) {
            return;
        }
        postfixe(n.gauche, action);
        postfixe(n.droit, action);
        action.accept(n.valeur);
    }
}
