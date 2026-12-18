//Stockage des éléments en LIFO (historique)
package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;

/** Pile générique (LIFO) implémentée avec des noeuds chaînés. */
public class Pile<T> implements Iterable<T> {

    private static class Noeud<T> {
        private T valeur;
        private Noeud<T> dessous;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> sommet;
    private int taille;

    public void empiler(T valeur) {
        Noeud<T> n = new Noeud<>(valeur);
        n.dessous = sommet;
        sommet = n;
        taille++;
    }

    /** Retire et retourne le sommet (null si la pile est vide). */
    public T depiler() {
        if (sommet == null) {
            return null;
        }
        T v = sommet.valeur;
        sommet = sommet.dessous;
        taille--;
        return v;
    }

    /** Retourne le sommet sans le retirer (null si la pile est vide). */
    public T sommet() {
        return sommet == null ? null : sommet.valeur;
    }

    public boolean estVide() {
        return sommet == null;
    }

    public int taille() {
        return taille;
    }

    public void vider() {
        sommet = null;
        taille = 0;
    }

    /** Parcourt du sommet vers le fond de la pile. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Noeud<T> cur = sommet;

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
                cur = cur.dessous;
                return v;
            }
        };
    }
}
