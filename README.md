# SnowRide
Projet ING2 - Gestion d'un domaine skiable

# SnowRide

rojet ING2 - Gestion d'un domaine skiable : application Java en console pour gérer
un domaine skiable représenté par un graphe orienté valué (points = sommets, tronçons de piste et
remontées = arcs).

## Lancer l'application

1. Ouvrir le dossier du projet dans IntelliJ IDEA (JDK 21 ou plus récent).
2. Lancer la classe `snowride.Main` **depuis la racine du projet** (répertoire de travail par défaut
   d'IntelliJ), sinon les dossiers `domaines/` et `essais/` ne sont pas trouvés.
3. Au démarrage, le domaine d'exemple est chargé. L'option 4 permet d'en charger un autre,
   l'option 5 de charger un jeu de test.

Le menu principal correspond au **profil usager** ; l'option 6 permet de **passer en profil gestionnaire**
(ouverture et fermeture, étude des fermetures, sauvegarde de l'état, analyse des capacités).

## Lancer les tests

Clic droit sur le dossier `test` → *Run 'All Tests'* (JUnit 5). Les tests utilisent le domaine
d'exemple (`DomaineExemple` et `domaines/Domaine d'exemple/`).

## Fonctionnalités

- Consultation des points, des installations ouvertes et des équipements.
- Itinéraire le plus rapide, le plus court ou avec le moins de remontées (Dijkstra), avec niveau
  maximal, types de remontées exclus et installations à éviter.
- Parcours de glisse de N descentes (avec ou sans retour au départ, durée maximale).
- Gestionnaire : ouverture et fermeture, points accessibles, simulation d'une fermeture (parcours en
  largeur), sauvegarde de l'état dans `etat.csv`.
- Nouveau besoin client : charge des remontées, flot maximal et goulots d'étranglement
  (Edmonds-Karp), simulation d'une augmentation de capacité ou d'une remontée doublée.

## Données

Chaque domaine est un dossier contenant `points.csv`, `pistes.csv`, `liaisons.csv`,
`equipements.csv`, `etat.csv` et, en option, `flux.csv` (groupes de skieurs). Les lignes commençant
par `#` sont des commentaires.

- `domaines/Domaine d'exemple` : domaine fictif des rendus (5 points, 7 pistes, 4 remontées).
- `domaines/Brévent-Flégère - secteur du Brévent` : extrait simplifié d'un secteur réel (noms et
  niveaux d'après le plan officiel, valeurs numériques approchées).
- `essais/` : jeux de test (tronçons multiples, égalité, fermeture critique, sans solution,
  grand domaine de 100 points, et cinq fichiers d'erreurs qui doivent être refusés).

## Organisation du code

- `snowride.modele` : le graphe (`DomaineSkiable`, `Point`, `Liaison`, `TronconPiste`, `Remontee`,
  `Piste`, `Equipement`).
- `snowride.modele.algo` : `Dijkstra`, `Accessibilite`, `ParcoursGlisse`, `FlotMaximal`,
  `AnalyseCapacite`, `CriteresRecherche`, `Itineraire`.
- `snowride.donnees` : lecture des CSV (`ChargementDomaine`), sauvegarde (`SauvegardeEtat`).
- `snowride.controleur` et `snowride.vue` : `ControleurStation` et `MenuConsole` (MVC).