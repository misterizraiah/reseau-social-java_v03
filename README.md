# Mini-réseau social en Java (Swing)

Projet « Structures de données » — toutes les structures sont écrites à la main (aucune collection Java interdite).

## Structure
- `src/structures` : Pile<T>, File<T>, ListeSimple<T>, ListeDouble<T>, ListeCirculaire<T>, ArbreBinaire<T>, Graphe<T>
- `src/modeles` : Utilisateur, Publication, Story, Message
- `src/services` : ReseauSocial (logique métier)
- `src/ui` : interface Swing (un onglet par module du sujet)
- `src/tests` : tests console de la logique

## Correspondance sujet -> structure
| Module | Structure |
|---|---|
| 2.1 Utilisateurs (index par id) | ArbreBinaire<Utilisateur> |
| 2.2 Publications d'un utilisateur | ListeSimple<Publication> |
| 2.3 Fil d'actualité | ListeDouble<Publication> |
| 2.4 Stories | ListeCirculaire<Story> |
| 2.5 Messages reçus | File<Message> |
| 2.6 Historique de navigation | Pile<Integer> |
| 2.7 Relations (BFS, DFS, amis communs, suggestions) | Graphe<Integer> (listes d'adjacence en ListeSimple) |

Menu Données > « Charger des données de démonstration » : comptes alice, bob, clara, david, emma (mot de passe 1234).
