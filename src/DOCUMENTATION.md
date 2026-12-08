# Satellites et balises — documentation de l'état actuel

> Document établi à partir du code présent dans `src/`, du scénario de démonstration et des tests de `tests/`. Il distingue explicitement les fonctions réalisées des propositions de conception. Les exemples de commandes et de sauvegarde ci-dessous **ne sont pas exécutables dans la version actuelle**.

## 1. Résumé pour reprendre le projet

Le projet est une application Java 21 qui simule plusieurs balises marines et satellites, puis montre leur évolution dans une fenêtre Swing. Un scénario initial est écrit dans le code. Chaque pas représente une seconde simulée. Les balises explorent selon quatre types de déplacement, remontent quand leur mémoire est pleine ou que leur durée de collecte est atteinte, puis attendent un satellite à portée. La fenêtre affiche les positions, les états et les liaisons actives.

Les capteurs de température et de salinité produisent des mesures que les balises stockent dans leur mémoire. Le satellite reçoit les mesures en un lot à la fin d'une connexion réussie. Le langage de commandes et la sauvegarde restent à réaliser.

### Correspondance avec le sujet

| Attente du sujet | État actuel | Où le constater |
| --- | --- | --- |
| Plusieurs balises et satellites | Réalisé : 4 balises et 3 satellites dans l'exemple | `demo/ScenarioExemple.java` |
| Déplacements variés | Réalisé : horizontal, vertical, stationnaire, sinusoïdal | `data/Deplacement/` |
| Satellite fixe ou mobile, disponibilité, portée | Réalisé de façon simplifiée : projection sur un axe périodique, vitesse nulle possible, un seul lien à la fois | `data/Satellite.java`, `data/Domaine.java` |
| Cycle collecte → remontée → attente → transmission | Cycle réalisé avec transfert en fin de connexion | `data/Balise.java`, `data/EtatBalise.java` |
| Équipements, mesures de plusieurs natures, mémoire limitée | Réalisé pour la température et la salinité | `data/Instrument.java`, `data/Mesure.java`, `data/MemoireBalise.java` |
| Visualisation et commandes de lecture | Réalisé : scène Swing, démarrer, pause, pas suivant, vitesse | `gui/` |
| Création/modification par langage, représentation abstraite, analyseur/interpréteur | Non réalisé ; configuration Java dans le scénario | `demo/ScenarioExemple.java` |
| Sauvegarde de l'état et reprise après redémarrage | Non réalisé | Aucun mécanisme de lecture/écriture d'état dans `src/` |
| Tests et démonstrations | Réalisés pour les fonctions présentes, incomplets pour le sujet entier | `tests/`, `demo/SimulationDemo.java` |

## 2. Lancer et observer le programme

Dans IntelliJ, utiliser le projet avec **JDK 21**, compiler, puis lancer `Main.main()`. `Main` crée une simulation neuve grâce à `ScenarioExemple.creerSimulation()` et ouvre une seule fenêtre. La bibliothèque graphique Nicellipse est incluse dans le projet et déclarée comme source avec le préfixe de package `Nicellipse.src` dans le fichier `.iml`.

Depuis la racine du projet, en ligne de commande :

```sh
mkdir -p out/app
find src Nicellipse/src -name '*.java' > out/app-sources.txt
javac --release 21 -encoding UTF-8 -d out/app @out/app-sources.txt
java -cp out/app Main
```

`Démarrer` lance le minuteur, `Pause` l'arrête, `Pas suivant` avance d'un pas en pause et `Vitesse` règle la cadence à 1, 2, 5 ou 10 pas par seconde réelle. **Un pas du modèle correspond toujours à une seconde simulée.** Fermer la fenêtre arrête le minuteur. La simulation repart du scénario initial au prochain lancement.

La démonstration texte, qui utilise le même modèle sans interface, se lance avec :

```sh
java -cp out/app demo.SimulationDemo
```

Elle montre le scénario initial, une concurrence entre deux balises pour un satellite, une perte de portée et un changement de stratégie de déplacement pendant l'exécution.

### Scénario fourni

Le domaine a une largeur de **1 000 m** et une profondeur maximale de **100 m**. Les balises initiales sont `BAL-H` (horizontale), `BAL-V` (verticale), `BAL-F` (stationnaire) et `BAL-S` (sinusoïdale). Les satellites sont `SAT-LENT` (12 m/pas), `SAT-RAPIDE` (25 m/pas) et `SAT-FIXE` (0 m/pas). Les positions, portées, vitesses, durées et vitesses de remontée exactes sont dans `demo/ScenarioExemple.java`. Pour changer ce scénario aujourd'hui, il faut modifier ce fichier Java et recompiler.

## 3. Modèle et choix de conception réalisés

### 3.1 Domaine, positions et temps

`Position` est un objet immuable contenant `x` et `profondeur`, en mètres. La surface est à profondeur 0. `Domaine` fixe la largeur et la profondeur maximale. L'axe horizontal est **périodique** : à la limite droite on revient à gauche. La profondeur est bornée entre 0 et le fond. `normaliser` ramène une position dans ces limites ; `distanceHorizontale` prend le plus court chemin, y compris au passage de la frontière périodique.

Cette représentation réduit le problème spatial à une coupe 2D et permet de calculer simplement la portée. Ce n'est pas une orbite physique ni une carte géographique. Le satellite a une **projection à la surface** (`profondeur = 0`) ; sa position sur le schéma orbital vient du même `x`. La classe `Satellite` accepte actuellement une vitesse signée : une valeur négative ferait aller un satellite dans l'autre sens, alors que le sujet demande un sens commun. Le scénario fourni utilise uniquement des vitesses positives ou nulles.

`Simulation` contient le domaine, les listes de balises et de satellites et `numeroPas`. Elle copie les listes à la construction et vérifie que les positions sont valides et que les identifiants sont uniques **dans chaque catégorie**. Les entités elles-mêmes restent modifiables par leurs méthodes. Il n'existe pas encore d'ajout ou de suppression dynamique ; les listes sont fixes après construction. L'unicité d'un nom entre une balise et un satellite n'est pas imposée.

Un appel à `Simulation.avancer()` exécute, dans cet ordre :

1. mémoriser les balises déjà en `ATTENTE` au début du pas ;
2. déplacer tous les satellites ;
3. faire évoluer chaque balise, avec libération éventuelle de son satellite ;
4. proposer les satellites disponibles aux balises qui attendaient déjà ;
5. incrémenter `numeroPas`.

La séparation des étapes rend le résultat déterministe dans ce programme à un seul fil d'exécution. Une balise qui vient juste d'arriver en surface ou qui perd sa connexion reste visiblement en `ATTENTE` jusqu'au pas suivant. En cas de concurrence, l'ordre des balises puis l'ordre des satellites dans leurs listes départage les demandes. Une libération est traitée avant les nouvelles réservations du même pas.

### 3.2 Déplacements : patron Strategy

`Balise` possède un objet `Deplacement` qui calcule sa position pendant `COLLECTE`. Les quatre implémentations sont :

| Implémentation | Règle pendant l'exploration |
| --- | --- |
| `DeplacementHorizontal` | `x = x₀ + vitesse × pas`, profondeur constante |
| `DeplacementVertical` | `x` constant, profondeur `= p₀ + vitesse × pas` |
| `DeplacementStationnaire` | position constante |
| `DeplacementSinusoidal` | dérive horizontale et profondeur `= p₀ + amplitude × sin(2π × (pas mod période)/période)` |

Les positions calculées sont normalisées par le domaine. Le calcul se base sur une **origine d'exploration** et un compteur local, ce qui évite l'accumulation d'erreurs dues à des déplacements répétés. `changerDeplacement` permet de remplacer la stratégie pendant l'exécution : l'origine et la phase locale repartent de la position courante, mais le temps de collecte déjà écoulé n'est pas remis à zéro. La remontée utilise sa propre vitesse, indépendamment de la stratégie choisie.

Ce découpage permet d'ajouter un type de déplacement en implémentant `Deplacement`. Il faudrait ensuite le rendre configurable dans le futur langage et le futur format de sauvegarde.

### 3.3 États, interactions et portée

Une balise commence en `COLLECTE`. Chaque pas de collecte déplace la balise, incrémente `pasCollecte` et stocke les mesures dans les places disponibles. Une mémoire pleine ou une durée de collecte atteinte déclenche `REMONTEE`. Chaque pas de remontée diminue la profondeur de `vitesseRemontee` jusqu'à 0, puis elle passe à `ATTENTE`. Une balise en attente cherche un satellite **disponible et à portée**. Une réservation place la balise en `TRANSMISSION`, sans consommer encore un pas de transmission.

La portée est satisfaite si la balise est exactement à la surface et si la distance horizontale périodique est inférieure ou égale à `portee`. Un satellite est disponible quand `baliseConnectee == null`. Une balise connectée garde aussi une référence vers ce satellite. Ces références réciproques représentent une connexion exclusive. Si le satellite sort de portée, la balise libère la connexion, revient à `ATTENTE` et son compteur de transmission repartira de zéro à la prochaine réservation. Si la connexion tient pendant `dureeTransmission` pas, le satellite archive le lot avec l'identifiant de la balise source. La balise vide alors sa mémoire, libère le satellite et revient à `COLLECTE` depuis sa position de surface.

#### Diagramme UML de classes — code existant, simplifié

```mermaid
classDiagram
    class Simulation {
      -Domaine domaine
      -List~Balise~ balises
      -List~Satellite~ satellites
      -long numeroPas
      +avancer() void
    }
    class Domaine {
      -double largeur
      -double profondeurMax
      +normaliser(x, profondeur) Position
      +distanceHorizontale(a, b) double
    }
    class Position {
      -double x
      -double profondeur
    }
    class Balise {
      -EtatBalise etat
      -Deplacement deplacement
      -Position origineExploration
      -int pasCollecte
      -int pasTransmission
      -Satellite satellite
      +changerDeplacement(nouveau) void
    }
    class Satellite {
      -double vitesse
      -double portee
      -Balise baliseConnectee
      +estDisponible() boolean
      +estAPortee(position, domaine) boolean
    }
    class Deplacement {
      <<interface>>
      +calculerPosition(origine, pas, domaine) Position
    }
    class DeplacementHorizontal
    class DeplacementVertical
    class DeplacementStationnaire
    class DeplacementSinusoidal
    class EtatBalise {
      <<enumeration>>
      COLLECTE
      REMONTEE
      ATTENTE
      TRANSMISSION
    }
    Simulation *-- Domaine
    Simulation o-- Balise
    Simulation o-- Satellite
    Balise --> Position
    Satellite --> Position
    Balise --> EtatBalise
    Balise --> Deplacement
    Balise o-- Instrument
    Balise *-- MemoireBalise
    MemoireBalise *-- Mesure
    Instrument ..> Mesure : produit
    Instrument <|.. CapteurTemperature
    Instrument <|.. CapteurSalinite
    Balise --> Satellite : connexion active
    Satellite --> Balise : réservation active
    Deplacement <|.. DeplacementHorizontal
    Deplacement <|.. DeplacementVertical
    Deplacement <|.. DeplacementStationnaire
    Deplacement <|.. DeplacementSinusoidal
```

Les deux références de connexion sont nulles hors d'un échange. `Simulation` organise l'évolution ; `Domaine` centralise les contraintes spatiales ; `Deplacement` isole l'algorithme variable ; `Balise` conserve l'état du cycle. Les flèches vers `Position` indiquent une valeur conservée par l'entité, pas une position partagée et modifiable.

#### Diagramme UML d'états — balise actuelle

```mermaid
stateDiagram-v2
    [*] --> COLLECTE
    COLLECTE --> REMONTEE: mémoire pleine ou durée atteinte
    REMONTEE --> ATTENTE: profondeur = 0
    ATTENTE --> TRANSMISSION: satellite disponible et à portée
    TRANSMISSION --> ATTENTE: portée perdue / libérer, compteur = 0
    TRANSMISSION --> COLLECTE: durée atteinte / transférer, vider, libérer
```

La saturation déclenche la remontée dès le pas où la dernière place est occupée.

#### Diagramme UML de séquence — réservation et fin d'une connexion

```mermaid
sequenceDiagram
    participant UI as Fenêtre ou démo
    participant S as Simulation
    participant Sat as Satellite
    participant B as Balise en attente
    UI->>S: avancer()
    S->>Sat: avancer(domaine)
    S->>B: avancer(domaine)
    S->>B: chercherSatellite(satellites, domaine)
    B->>Sat: estAPortee(position, domaine)
    B->>Sat: reserver(B)
    Sat-->>B: true
    Note over B,Sat: références réciproques, état TRANSMISSION
    loop Pas suivants tant que la portée tient
        UI->>S: avancer()
        S->>Sat: avancer(domaine)
        S->>B: avancer(domaine)
        B->>Sat: estAPortee(position, domaine)
    end
    B->>Sat: recevoir(B, mesures)
    B->>B: vider la mémoire
    B->>Sat: liberer(B)
    Note over B,Sat: références effacées, retour à COLLECTE
```

Si la portée est perdue dans la boucle, la balise libère le satellite et revient à `ATTENTE` avec toutes ses mesures.

## 4. Visualisation et relation avec le modèle

`Main` transmet la **même instance** de `Simulation` à `SimulationWindow`, `SimulationAnimation` et `SimulationPanel`. La fenêtre contient les contrôles. `SimulationAnimation` utilise un `javax.swing.Timer` : à chaque événement, elle appelle `simulation.avancer()` puis demande un rafraîchissement. Les événements Swing et les mises à jour du modèle se font sur le thread d'interface. `SimulationPanel` lit les entités existantes et transforme leurs coordonnées en pixels ; il ne décide ni de leurs mouvements ni des connexions.

En haut, les satellites sont dessinés sur des ellipses schématiques dont la taille aide à distinguer les marqueurs. En bas, les balises sont placées selon `x` et la profondeur. Les couleurs indiquent l'état des balises et la disponibilité des satellites. La ligne pointillée montre la connexion active. La vue affiche aussi les identifiants et les positions. La démonstration console affiche les mesures et l'occupation des mémoires. Les marqueurs graphiques sont créés au démarrage pour les entités initiales.

L'inspecteur `BaliseInspector` affiche l'état, la position, les instruments, l'occupation de la mémoire et les mesures de la balise sélectionnée. L'utilisateur la choisit dans la liste ou clique sur son marqueur. L'inspecteur lit le même modèle que la scène à chaque rafraîchissement. Les mesures les plus récentes apparaissent en haut du tableau. L'inspecteur affiche la progression de la connexion, puis le dernier lot remis au satellite. La barre retombe à zéro dès que le lot est archivé.

**Justification :** garder les règles dans `data/` et la conversion graphique dans `gui/` permet d'utiliser le même modèle dans la fenêtre et dans la démonstration console. Cela évite de dupliquer l'état des balises dans l'interface. La limite actuelle est un couplage direct de la vue aux objets du modèle et une mise à jour sur le thread Swing ; si les calculs deviennent longs, il faudra prévoir une exécution hors interface et des instantanés cohérents pour l'affichage.

## 5. Instruments, mesures et mémoire

| Classe | Responsabilité |
| --- | --- |
| `Instrument` | Définit l'opération `mesurer(position, numeroPas)`. |
| `CapteurTemperature` | Calcule une température fictive en °C selon la profondeur. |
| `CapteurSalinite` | Calcule une salinité fictive en g/kg selon la profondeur. |
| `Mesure` | Conserve le type, la valeur, l'unité, le numéro du pas, la position et l'identifiant du capteur dans un record immuable. |
| `MemoireBalise` | Stocke les mesures dans l'ordre de collecte et limite leur nombre à la capacité configurée. |

La balise se déplace puis interroge ses instruments dans leur ordre de configuration. Les mesures portent le numéro du pas en cours. S'il ne reste qu'une place, le premier instrument de la liste remplit cette place et l'échantillonnage s'arrête pour ce pas. La liste retournée par `getMesures()` est une copie en lecture seule.

Les valeurs sont déterministes pour faciliter la démonstration et la vérification. Pour ajouter un capteur qui produit une valeur scalaire, comme un capteur de turbidité, il suffit d'implémenter `Instrument` et de l'ajouter à la configuration d'une balise. Pour un courantomètre, il restera à définir comment représenter ensemble la vitesse et la direction.

Dans la démonstration, `BAL-H` embarque les deux capteurs et sa mémoire de 11 places se remplit au pas 6. `BAL-V` embarque un capteur de température et commence sa remontée après 6 pas sur le critère de durée, avec 6 mesures pour 12 places.

À la fin d'une connexion réussie, `Satellite` stocke une copie immuable du lot et la balise vide sa mémoire. Une perte de portée laisse la mémoire intacte pour la prochaine tentative.

## 6. Langage de commandes — représentation et syntaxe proposées

**État actuel :** pas de fichier de commandes, grammaire, analyseur, AST ni interpréteur. La construction de la simulation est codée dans `ScenarioExemple`. La proposition qui suit sert de base de conception et d'exemples à mettre à l'épreuve, conformément au sujet.

### 6.1 Représentation abstraite

Un `Programme` serait une suite ordonnée de `Commande`. Les commandes envisagées sont `DefinirDomaine`, `CreerSatellite`, `CreerBalise`, `SupprimerEntite`, `ConfigurerSatellite`, `ConfigurerBalise`, `ChangerDeplacement`, `AjouterInstrument`, `RetirerInstrument`, `PersonnaliserEntite`, `Avancer`, `Demarrer`, `Pause`, `Sauvegarder` et `Charger`. Une `SpecificationDeplacement` porte un type et ses paramètres ; une `SpecificationInstrument` fait de même. Les références aux entités se font par identifiant, résolu par l'interpréteur au moment de l'exécution. La représentation abstraite ne contient pas les mots clés, les points-virgules ni les autres détails de saisie.

Exemple d'arbre abstrait pour les premières lignes du programme A :

```text
Programme[
  DefinirDomaine(largeur=1000, profondeurMax=100),
  CreerSatellite(id="SAT1", x=100, vitesse=12, portee=160),
  CreerBalise(id="B1", x=140, profondeur=28,
              deplacement=Horizontal(vitesse=6),
              dureeCollecte=8, dureeTransmission=4, vitesseRemontee=14,
              capaciteMemoire=20),
  AjouterInstrument(balise="B1", type=Temperature, id="T1")
]
```

Le champ `capaciteMemoire` traduit le paramètre `memoire` du programme en nombre de mesures.

### 6.2 Syntaxe concrète candidate — **non implémentée**

Conventions proposées : une commande par ligne, chaînes entre guillemets, nombres décimaux avec point, `#` pour un commentaire. Les identifiants doivent être uniques dans tout le programme ; les références doivent désigner une entité existante du bon type. `avancer N` réalise N pas et `pause` arrête l'animation. Les unités sont celles du modèle : mètres, mètres par pas et nombre de pas.

**Programme A — construire une simulation avec deux capteurs :**

```text
domaine largeur 1000 profondeur 100
satellite "SAT1" x 100 vitesse 12 portee 160
balise "B1" x 140 profondeur 28 collecte 8 transmission 4 remontee 14 mouvement horizontal 6 memoire 20
instrument "T1" type temperature sur "B1"
instrument "S1" type salinite sur "B1"
avancer 15
```

**Programme B — plusieurs entités, stratégies et personnalisation :**

```text
domaine largeur 200 profondeur 50
satellite "FIXE" x 50 vitesse 0 portee 30
satellite "MOBILE" x 150 vitesse 5 portee 20
balise "VERT" x 50 profondeur 20 collecte 6 transmission 3 remontee 5 mouvement vertical 2 memoire 10
balise "ONDE" x 140 profondeur 25 collecte 8 transmission 4 remontee 5 mouvement sinusoidal 2 8 6 memoire 12
instrument "C1" type courant sur "ONDE"
couleur "ONDE" "#22AAFF"
avancer 20
```

**Programme C — faire évoluer, supprimer et sauvegarder :**

```text
changer mouvement "ONDE" stationnaire
configurer "MOBILE" portee 40
retirer instrument "C1" de "ONDE"
supprimer "VERT"
avancer 10
sauvegarder "campagne-01.json"
```

Le programme C suppose que B a été exécuté avant lui. Ces exemples testent respectivement la construction, la diversité et la modification. Ils exposent aussi des questions à régler : le sort des mesures après le retrait d'un instrument, la suppression d'une balise connectée, l'actualisation des marqueurs de la vue et la validation d'un changement de portée en cours de connexion.

### 6.3 Analyse et interprétation envisagées

Une grammaire ANTLR pourrait transformer le texte en arbre syntaxique, puis un visiteur construirait l'AST ci-dessus. Une validation sémantique vérifierait les types, les plages de valeurs, l'unicité des identifiants et l'existence des références avec des erreurs indiquant ligne et colonne. L'interpréteur appliquerait ensuite les commandes dans leur ordre à une simulation. Pour permettre création et suppression à chaud, `Simulation` doit offrir des opérations contrôlées d'ajout/retrait, et la vue doit créer ou retirer les marqueurs correspondants. Une modification touchant une connexion active doit préserver les deux références réciproques. Il faudra préciser si une erreur arrête tout le programme de commandes ou seulement la commande concernée.

## 7. Persistance et reprise — mécanisme proposé, absent du code

**État actuel :** fermer l'application perd la simulation. Les classes du modèle ne proposent ni sérialisation ni reconstruction d'un état en cours. Rejouer `ScenarioExemple` repart du pas 0 et ne satisfait pas l'exigence de reprise.

Une solution possible est un **instantané de version définie** (par exemple JSON) écrit entre deux appels à `Simulation.avancer()`. Le contenu minimal est :

- version du format, dimensions du domaine et `numeroPas` ;
- pour chaque satellite : identifiant, position, vitesse, portée et identifiant de sa balise connectée, s'il y en a une ;
- pour chaque balise : identifiant, position, état, stratégie et paramètres, origine d'exploration, `pasExploration`, `pasCollecte`, `pasTransmission`, durées, vitesse de remontée et identifiant du satellite connecté ;
- inventaire et configuration des instruments, capacité et contenu exact de la mémoire, archives des satellites et bilan du dernier transfert de chaque balise ;
- si le langage ou la vue les ajoute : paramètres d'affichage et autres configurations nécessaires à la reprise.

`pasExploration` et `origineExploration` sont nécessaires pour reprendre une trajectoire sinusoidale à la bonne phase. Les identifiants de connexion sont nécessaires pour retrouver qui occupe quel satellite. Le fichier ne doit pas contenir deux copies indépendantes des objets liés : après lecture, on crée d'abord tous les objets, puis on résout les identifiants pour reconstruire les références réciproques. On valide alors les invariants : une seule balise par satellite, connexion symétrique, état `TRANSMISSION` pour une balise connectée, positions et compteurs valides. Une version de format facilite les évolutions futures.

Le point de sauvegarde cohérent est **après un pas complet** ou lorsque l'animation est en pause, sur le thread qui modifie le modèle. Cela évite d'écrire après le déplacement des satellites mais avant la libération des connexions. Pour limiter un fichier incomplet, écrire d'abord dans un fichier temporaire, puis le remplacer après succès. La reprise charge le fichier, reconstruit le modèle, affiche son `numeroPas` et ses positions, puis attend une action `Start` ou `Next step` ; le prochain pas continue depuis l'état reconstruit.

**Scénario de démonstration à réaliser :** lancer plusieurs balises avec des instruments, attendre qu'au moins une mémoire contienne des mesures et qu'une connexion soit active, mettre en pause après un pas, sauvegarder, noter le numéro de pas/positions/états/mesures/liaisons, quitter complètement l'application, relancer et charger le fichier. Comparer ces valeurs, puis avancer d'un pas et vérifier la continuité de la trajectoire, des compteurs et du transfert. Ce scénario n'est **pas** exécutable avec la version actuelle.

## 8. Validation disponible et manquante

Les tests sont des programmes Java simples, sans framework. Depuis la racine du projet, après compilation du §2 :

```sh
mkdir -p out
javac --release 21 -encoding UTF-8 -cp out/app -d out/app tests/ModelCheck.java tests/SimulationCheck.java
java -cp out/app ModelCheck
java -Djava.awt.headless=true -cp out/app SimulationCheck
```

`SimulationCheck` écrit `out/simulation-check.png` : le dossier `out/` doit donc exister dans le répertoire depuis lequel on lance le test. `ModelCheck` couvre notamment quatre stratégies, bornes du domaine, changement de stratégie, durées et transitions, attente, concurrence, perte/reconnexion, portée et invariants sur 500 pas. `SimulationCheck` vérifie le lien entre vue et modèle, le dessin d'une connexion, la redimension, et démarrer/pause/reprise du minuteur. Lors de la rédaction de ce document, les deux programmes ont réussi avec Java 21 ; le test graphique a été lancé depuis un répertoire temporaire contenant `out/`.

Une vérification Java séparée a confirmé les deux types de mesures, leurs métadonnées, la saturation à 11 places, la remontée sur durée avec une mémoire partiellement remplie et la conservation des données après une connexion. Il reste à intégrer ces vérifications à la suite de tests du projet. Les prochaines fonctionnalités nécessiteront aussi des tests de transfert, de commandes et de reprise dans un nouveau processus.

## 9. Ordre conseillé pour terminer le sujet

1. Adapter `Simulation` et `SimulationPanel` à l'ajout et au retrait d'entités.
2. Stabiliser l'AST et les trois programmes d'exemple ; écrire la grammaire, l'analyseur, la validation et l'interpréteur. Vérifier les exemples de bout en bout.
3. Ajouter un instantané complet et sa restauration, avec reconstruction des connexions par identifiants, puis démontrer l'arrêt et le redémarrage dans deux processus distincts.
4. Mettre à jour ces diagrammes et cette documentation selon le code réellement livré, puis exécuter tous les tests.

Cette progression commence par les données que le langage doit configurer et que la sauvegarde doit conserver. Elle évite de définir un format de fichier ou des commandes autour d'un modèle encore incomplet.
