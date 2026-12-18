//Stockage des éléments en FIFO (Messages reçus)
package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/** File générique (FIFO) implémentée avec des noeuds chaînés. */
public class File<T> implements Iterable<T> {

    private static class Noeud<T> {
        private T valeur;
        private Noeud<T> suivant;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> tete;
    private Noeud<T> queue;
    private int taille;

    public void enfiler(T valeur) {
        Noeud<T> n = new Noeud<>(valeur);
        if (queue == null) {
            tete = n;
        } else {
            queue.suivant = n;
        }
        queue = n;
        taille++;
    }

    /** Retire et retourne le premier élément (null si la file est vide). */
    public T defiler() {
        if (tete == null) {
            return null;
        }
        T v = tete.valeur;
        tete = tete.suivant;
        if (tete == null) {
            queue = null;
        }
        taille--;
        return v;
    }

    /** Retourne le premier élément sans le retirer (null si la file est vide). */
    public T premier() {
        return tete == null ? null : tete.valeur;
    }

    public boolean estVide() {
        return tete == null;
    }

    public int taille() {
        return taille;
    }

    public T rechercher(Predicate<T> critere) {
        Noeud<T> n = tete;
        while (n != null) {
            if (critere.test(n.valeur)) {
                return n.valeur;
            }
            n = n.suivant;
        }
        return null;
    }

    /** Parcourt du premier au dernier arrivé. */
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
