
package structures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Liste doublement chaînée générique, avec un curseur de navigation. */
public class ListeDouble<T> implements Iterable<T> {

    private static class Noeud<T> {
        private T valeur;
        private Noeud<T> precedent;
        private Noeud<T> suivant;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> tete;
    private Noeud<T> queue;
    private Noeud<T> courant;
    private int taille;

    public boolean estVide() {
        return tete == null;
    }

    public int taille() {
        return taille;
    }

    public void ajouterFin(T valeur) {
        Noeud<T> n = new Noeud<>(valeur);
        if (tete == null) {
            tete = n;
            queue = n;
            courant = n;
        } else {
            n.precedent = queue;
            queue.suivant = n;
            queue = n;
        }
        taille++;
    }

    public void ajouterDebut(T valeur) {
        Noeud<T> n = new Noeud<>(valeur);
        if (tete == null) {
            tete = n;
            queue = n;
            courant = n;
        } else {
            n.suivant = tete;
            tete.precedent = n;
            tete = n;
        }
        taille++;
    }

    /** Insère l'élément en conservant l'ordre défini par le comparateur. */
    public void ajouterTrie(T valeur, Comparator<T> comparateur) {
        if (tete == null || comparateur.compare(valeur, tete.valeur) < 0) {
            ajouterDebut(valeur);
            return;
        }
        Noeud<T> cur = tete;
        while (cur.suivant != null && comparateur.compare(cur.suivant.valeur, valeur) <= 0) {
            cur = cur.suivant;
        }
        Noeud<T> n = new Noeud<>(valeur);
        n.precedent = cur;
        n.suivant = cur.suivant;
        if (cur.suivant != null) {
            cur.suivant.precedent = n;
        } else {
            queue = n;
        }
        cur.suivant = n;
        taille++;
    }

    /** Supprime le premier élément vérifiant le critère. */
    public boolean supprimer(Predicate<T> critere) {
        Noeud<T> n = tete;
        while (n != null) {
            if (critere.test(n.valeur)) {
                if (n.precedent != null) {
                    n.precedent.suivant = n.suivant;
                } else {
                    tete = n.suivant;
                }
                if (n.suivant != null) {
                    n.suivant.precedent = n.precedent;
                } else {
                    queue = n.precedent;
                }
                if (courant == n) {
                    courant = (n.suivant != null) ? n.suivant : n.precedent;
                }
                taille--;
                return true;
            }
            n = n.suivant;
        }
        return false;
    }

    /** Recherche un élément et place le curseur dessus s'il est trouvé. */
    public T rechercher(Predicate<T> critere) {
        Noeud<T> n = tete;
        while (n != null) {
            if (critere.test(n.valeur)) {
                courant = n;
                return n.valeur;
            }
            n = n.suivant;
        }
        return null;
    }

    public void parcoursAvant(Consumer<T> action) {
        Noeud<T> n = tete;
        while (n != null) {
            action.accept(n.valeur);
            n = n.suivant;
        }
    }

    public void parcoursArriere(Consumer<T> action) {
        Noeud<T> n = queue;
        while (n != null) {
            action.accept(n.valeur);
            n = n.precedent;
        }
    }

    /** Élément sous le curseur (null si la liste est vide). */
    public T courant() {
        return courant == null ? null : courant.valeur;
    }

    /** Avance le curseur ; retourne null (sans bouger) si on est à la fin. */
    public T suivant() {
        if (courant == null || courant.suivant == null) {
            return null;
        }
        courant = courant.suivant;
        return courant.valeur;
    }

    /** Recule le curseur ; retourne null (sans bouger) si on est au début. */
    public T precedent() {
        if (courant == null || courant.precedent == null) {
            return null;
        }
        courant = courant.precedent;
        return courant.valeur;
    }

    public boolean aSuivant() {
        return courant != null && courant.suivant != null;
    }

    public boolean aPrecedent() {
        return courant != null && courant.precedent != null;
    }

    public void allerAuDebut() {
        courant = tete;
    }

    public void allerALaFin() {
        courant = queue;
    }

    public void vider() {
        tete = null;
        queue = null;
        courant = null;
        taille = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Noeud<T> cur = tete;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public T next() {
                if (cur == null) {
                    throw new NoSuchElementException();
                }
                T v = cur.valeur;
                cur = cur.suivant;
                return v;
            }
        };
    }
}
