//Gestion des stories
package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Liste circulaire générique : après le dernier élément, on revient au premier. */
public class ListeCirculaire<T> implements Iterable<T> {

    private static class Noeud<T> {
        private T valeur;
        private Noeud<T> suivant;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> tete;
    private Noeud<T> queue; // queue.suivant == tete
    private Noeud<T> courant;
    private int taille;

    public boolean estVide() {
        return taille == 0;
    }

    public int taille() {
        return taille;
    }

    public void ajouter(T valeur) {
        Noeud<T> n = new Noeud<>(valeur);
        if (tete == null) {
            tete = n;
            queue = n;
            n.suivant = n;
            courant = n;
        } else {
            n.suivant = tete;
            queue.suivant = n;
            queue = n;
        }
        taille++;
    }

    public boolean supprimer(Predicate<T> critere) {
        if (tete == null) {
            return false;
        }
        Noeud<T> precedent = queue;
        Noeud<T> n = tete;
        for (int i = 0; i < taille; i++) {
            if (critere.test(n.valeur)) {
                if (taille == 1) {
                    tete = null;
                    queue = null;
                    courant = null;
                } else {
                    precedent.suivant = n.suivant;
                    if (n == tete) {
                        tete = n.suivant;
                    }
                    if (n == queue) {
                        queue = precedent;
                    }
                    if (courant == n) {
                        courant = n.suivant;
                    }
                }
                taille--;
                return true;
            }
            precedent = n;
            n = n.suivant;
        }
        return false;
    }

    /** Recherche un élément et place le curseur dessus s'il est trouvé. */
    public T rechercher(Predicate<T> critere) {
        Noeud<T> n = tete;
        for (int i = 0; i < taille; i++) {
            if (critere.test(n.valeur)) {
                courant = n;
                return n.valeur;
            }
            n = n.suivant;
        }
        return null;
    }

    public T courant() {
        return courant == null ? null : courant.valeur;
    }

    /** Passe à l'élément suivant (revient au premier après le dernier). */
    public T suivant() {
        if (courant == null) {
            return null;
        }
        courant = courant.suivant;
        return courant.valeur;
    }

    /** Revient à l'élément précédent (va au dernier si on est sur le premier). */
    public T precedent() {
        if (courant == null) {
            return null;
        }
        Noeud<T> n = courant;
        while (n.suivant != courant) {
            n = n.suivant;
        }
        courant = n;
        return courant.valeur;
    }

    /** Parcourt exactement un tour complet à partir du premier élément. */
    public void parcourirCirculairement(Consumer<T> action) {
        Noeud<T> n = tete;
        for (int i = 0; i < taille; i++) {
            action.accept(n.valeur);
            n = n.suivant;
        }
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
            private int vus = 0;

            @Override
            public boolean hasNext() {
                return vus < taille;
            }

            @Override
            public T next() {
                if (vus >= taille) {
                    throw new NoSuchElementException();
                }
                T v = cur.valeur;
                cur = cur.suivant;
                vus++;
                return v;
            }
        };
    }
}
