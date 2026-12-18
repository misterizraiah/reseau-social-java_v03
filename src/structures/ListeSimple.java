//Gestion d'une liste à sens unique
package structures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Liste simplement chaînée générique, implémentée manuellement. */
public class ListeSimple<T> implements Iterable<T> {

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

    public boolean estVide() {
        return tete == null;
    }

    public int taille() {
        return taille;
    }

    /** Ajoute un élément à la fin de la liste. */
    public void ajouter(T valeur) {
        Noeud<T> n = new Noeud<>(valeur);
        if (tete == null) {
            tete = n;
            queue = n;
        } else {
            queue.suivant = n;
            queue = n;
        }
        taille++;
    }

    public void ajouterEnTete(T valeur) {
        Noeud<T> n = new Noeud<>(valeur);
        n.suivant = tete;
        tete = n;
        if (queue == null) {
            queue = n;
        }
        taille++;
    }

    /** Insère l'élément de façon à conserver la liste triée selon le comparateur. */
    public void ajouterTrie(T valeur, Comparator<T> comparateur) {
        if (tete == null || comparateur.compare(valeur, tete.valeur) < 0) {
            ajouterEnTete(valeur);
            return;
        }
        Noeud<T> courant = tete;
        while (courant.suivant != null && comparateur.compare(courant.suivant.valeur, valeur) <= 0) {
            courant = courant.suivant;
        }
        Noeud<T> n = new Noeud<>(valeur);
        n.suivant = courant.suivant;
        courant.suivant = n;
        if (n.suivant == null) {
            queue = n;
        }
        taille++;
    }

    /** Supprime le premier élément vérifiant le critère. */
    public boolean supprimer(Predicate<T> critere) {
        Noeud<T> precedent = null;
        Noeud<T> courant = tete;
        while (courant != null) {
            if (critere.test(courant.valeur)) {
                if (precedent == null) {
                    tete = courant.suivant;
                } else {
                    precedent.suivant = courant.suivant;
                }
                if (courant == queue) {
                    queue = precedent;
                }
                taille--;
                return true;
            }
            precedent = courant;
            courant = courant.suivant;
        }
        return false;
    }

    /** Retourne le premier élément vérifiant le critère, ou null. */
    public T rechercher(Predicate<T> critere) {
        Noeud<T> courant = tete;
        while (courant != null) {
            if (critere.test(courant.valeur)) {
                return courant.valeur;
            }
            courant = courant.suivant;
        }
        return null;
    }

    public boolean contient(Predicate<T> critere) {
        return rechercher(critere) != null;
    }

    public T obtenir(int index) {
        if (index < 0 || index >= taille) {
            throw new IndexOutOfBoundsException("Index invalide : " + index);
        }
        Noeud<T> courant = tete;
        for (int i = 0; i < index; i++) {
            courant = courant.suivant;
        }
        return courant.valeur;
    }

    public void parcourir(Consumer<T> action) {
        Noeud<T> courant = tete;
        while (courant != null) {
            action.accept(courant.valeur);
            courant = courant.suivant;
        }
    }

    public void vider() {
        tete = null;
        queue = null;
        taille = 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Noeud<T> courant = tete;

            @Override
            public boolean hasNext() {
                return courant != null;
            }

            @Override
            public T next() {
                if (courant == null) {
                    throw new NoSuchElementException();
                }
                T v = courant.valeur;
                courant = courant.suivant;
                return v;
            }
        };
    }
}
