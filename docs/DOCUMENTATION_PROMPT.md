# Mission : documentation du projet Satellites et balises

## 1. Contexte et objectif

Nous sommes des étudiants en Master 2 Informatique. Notre projet universitaire « Satellites et balises » consiste à simuler des balises marines qui collectent des mesures et les transmettent à des satellites, à visualiser cette simulation, à la piloter à l'aide d'un langage de commandes et à sauvegarder puis restaurer son état.

Une grande partie du projet a été réalisée avec l'aide de l'intelligence artificielle. Nous devons maintenant comprendre notre propre code et être capables de présenter notre réalisation, d'expliquer son fonctionnement et de justifier nos choix devant le professeur.

Tu disposes du code source dans IntelliJ, du sujet officiel dans le dossier `docs/` et des consignes générales dans `AGENTS.md`. Le lien du document Google Docs figure dans `AGENTS.md`. Google Workspace CLI (`gwscli`) est installé et authentifié.

Ta mission consiste à rédiger directement dans Google Docs une documentation universitaire professionnelle, simple, pédagogique et fidèle au code existant. Agis comme un enseignant en génie logiciel qui aide des étudiants à comprendre leur projet, et non comme un expert qui s'adresse uniquement à d'autres experts.

## 2. Analyse préalable

Avant toute rédaction :

- Lis `AGENTS.md` et le sujet officiel PDF dans `docs/` (notamment `Sujet.pdf` ou `Satellites_et_balises_sujet_complet(2).pdf`). Si le PDF est inaccessible, signale-le sans inventer son contenu.
- Examine les fichiers source, les packages, les classes, les interfaces, les méthodes importantes, la configuration, les exemples de commandes et les tests.
- Identifie le point d'entrée de l'application et suis les principaux parcours d'exécution dans le code.
- Compare les exigences du sujet avec les fonctionnalités effectivement présentes.
- Identifie les responsabilités, les relations entre les objets et les design patterns réellement employés.
- Vérifie les diagrammes existants et leur cohérence avec le code actuel.
- Identifie les fonctionnalités incomplètes, les limites et les incohérences éventuelles.
- Vérifie que le document Google Docs est accessible et lis son contenu existant avant de le modifier. Consulte les compétences et l'aide de `gwscli` pour utiliser les commandes disponibles.

Ne tire pas de conclusion à partir du seul nom d'une classe. Vérifie son implémentation et son utilisation réelle.

## 3. Règles de rédaction

Toute la documentation, y compris les légendes, tableaux, explications et réponses de soutenance, doit être en français. Conserve les identifiants du code dans leur langue originale.

- Utilise des phrases courtes, naturelles et faciles à comprendre.
- Adopte un style universitaire simple et professionnel, en utilisant « nous » pour présenter la réalisation.
- Évite les formulations commerciales, les expressions pompeuses et le jargon inutile.
- Explique chaque notion technique nouvelle avec un exemple concret du projet.
- Utilise les véritables noms des classes, méthodes, interfaces et fichiers. Indique les chemins pertinents pour que nous puissions les retrouver dans IntelliJ.
- Explique d'abord le problème, puis la solution, son fonctionnement et son intérêt.
- Ne reproduis pas des pages entières de code. Utilise des extraits courts et explique-les.
- Ne répète pas la même information dans plusieurs sections.
- N'invente aucune fonctionnalité, aucun pattern, aucun résultat de test et aucune décision passée.
- Distingue clairement ce qui est implémenté, partiellement implémenté, absent ou non vérifié.
- Lorsque la raison historique d'un choix est inconnue, explique l'intérêt technique observable de la solution sans prétendre connaître nos intentions initiales.

La compréhension prime sur la longueur. Nous devons pouvoir expliquer le document avec nos propres mots, sans apprendre des paragraphes par cœur.

## 4. Structure du rapport universitaire

### 4.1. Introduction

Présente le contexte de l'étude des océans, le rôle des balises et des satellites, la problématique et les quatre objectifs du sujet : simulation, visualisation, langage de commandes et reprise d'une simulation sauvegardée. Explique simplement ce que notre application permet réellement de faire.

### 4.2. Architecture générale

Présente l'organisation du projet, ses packages et les responsabilités de ses composants. Explique leurs relations, le point d'entrée et les étapes du démarrage de l'application.

Ajoute un tableau : Package | Responsabilité | Classes principales.

Explique la séparation des responsabilités, les dépendances entre les composants et les avantages ou limites de cette organisation. Ne qualifie pas l'architecture de MVC ou d'un autre modèle sans vérifier qu'elle y correspond.

### 4.3. Modélisation du monde simulé

Explique la représentation des satellites, des balises, des positions, du temps, des instruments, des mesures et de la mémoire. Pour chaque classe importante, présente sa responsabilité, ses attributs utiles, ses méthodes principales et ses relations avec les autres objets.

Explique les associations, compositions, héritages et interfaces réellement utilisés. Justifie leur intérêt dans le contexte du projet.

### 4.4. Déplacements et comportements

Explique le déplacement des satellites (vitesse, sens, cas géostationnaire si implémenté) et les comportements des balises. Décris les comportements disponibles, leur sélection, leur modification et leur exécution à chaque évolution de la simulation.

Montre, à partir du code, comment ajouter un nouveau comportement et quels fichiers devraient être modifiés. Ne modifie pas le code pour réaliser cet exemple.

### 4.5. Cycle de vie d'une balise

Explique le parcours complet d'une balise : exploration, collecte, stockage, déclenchement de la remontée, attente d'un satellite, transmission et reprise de la collecte. Adapte ce parcours à l'implémentation réelle.

Identifie les états, leurs transitions, leurs conditions et les méthodes responsables. Explique le rôle de la capacité mémoire et des autres conditions de déclenchement. Ajoute un diagramme d'états et un exemple d'exécution concret.

### 4.6. Instruments, mesures et mémoire

Présente les instruments et les types de mesures réellement disponibles. Explique comment une mesure est produite, quelles informations elle contient, comment elle est conservée et comment la capacité de stockage est gérée.

Suis une mesure de sa création jusqu'à sa transmission. Explique comment équiper une balise avec plusieurs instruments et comment introduire un nouvel instrument ou type de donnée, avec les classes concernées.

### 4.7. Communication entre balises et satellites

Explique les conditions de communication : disponibilité, position, état de la balise et autres conditions présentes dans le code. Décris le déclenchement, le déroulement et la fin du transfert, la gestion des données côté balise et satellite et la reprise de la collecte.

Précise comment plusieurs communications ou entités sont gérées si cela est implémenté. Ajoute un diagramme de séquence fondé sur les véritables appels de méthodes.

### 4.8. Moteur de simulation et interface graphique

Explique la gestion du temps, l'ordre de mise à jour des entités et la gestion des interactions. Décris le déroulement d'un pas de simulation avec un exemple.

Présente les composants graphiques importants, les informations affichées (positions, activités, équipements, communications) et la manière dont la visualisation récupère les données du modèle. Explique comment l'utilisateur interagit avec l'application et comment les changements deviennent visibles.

Justifie la séparation entre simulation et visualisation. Signale les éventuels couplages ou problèmes de synchronisation réellement observés.

### 4.9. Design patterns et choix de conception

Identifie uniquement les patterns effectivement utilisés. Pour chacun :

1. Quel problème résout-il ?
2. Quel est son principe, expliqué simplement ?
3. Quelles classes et interfaces correspondent à ses rôles ?
4. Comment fonctionne-t-il dans notre application ?
5. Quel avantage apporte-t-il ?
6. Quelles sont ses limites ?
7. Quelle autre solution aurait été possible ?

Donne un exemple concret et, si utile, un court extrait de code. Ne confonds pas un simple usage d'interface ou d'héritage avec la mise en œuvre d'un design pattern.

Explique également les choix d'encapsulation, de composition, d'héritage, de polymorphisme et de séparation des responsabilités lorsqu'ils sont pertinents pour le projet.

### 4.10. Langage de commandes

Cette partie est une dimension centrale du sujet.

Explique le rôle du langage et les opérations effectivement prises en charge : création et suppression d'entités, configuration, modification des comportements, ajout d'instruments, fonctionnement des entités et personnalisation visuelle.

Présente séparément :

- La syntaxe abstraite et la représentation des programmes en objets.
- La syntaxe concrète et les règles de grammaire.
- L'analyse lexicale et syntaxique, si présentes.
- ANTLR, uniquement s'il est réellement utilisé.
- La construction de la représentation abstraite (AST ou autre structure effective).
- L'interprétation, l'exécution des commandes et leurs effets sur le modèle.
- La gestion des erreurs et des commandes invalides.

Explique avec un exemple la différence entre syntaxe abstraite et syntaxe concrète. Suis une commande depuis sa saisie jusqu'à son effet dans la simulation en indiquant les classes et méthodes traversées.

Fournis plusieurs programmes d'exemple compatibles avec la grammaire et le code actuels. Explique chaque ligne. Vérifie leur validité si possible et indique s'ils ont été exécutés ou seulement examinés. Ajoute un diagramme de séquence de l'exécution d'une commande.

### 4.11. Persistance et restauration

Cette partie est également une dimension centrale du sujet.

Explique le mécanisme de sauvegarde, le format utilisé, les classes responsables, les informations effectivement conservées et les étapes de restauration.

Vérifie notamment la sauvegarde des entités, positions, caractéristiques, comportements, instruments, mesures, états, relations entre objets, interactions et informations nécessaires à la reprise de la simulation.

Explique comment les références entre objets sont préservées ou reconstruites, à quel moment la sauvegarde peut être réalisée et comment sa cohérence est garantie, si un tel mécanisme existe.

Précise ce qui se passe lors d'une sauvegarde pendant une communication. Si ce cas n'est pas géré ou n'a pas été vérifié, indique-le clairement.

Explique la différence entre sauvegarder la configuration initiale et sauvegarder l'état courant. Donne un scénario de démonstration complet : lancer la simulation, la faire évoluer, sauvegarder, fermer entièrement l'application, relancer, restaurer et vérifier la reprise depuis l'état sauvegardé.

Ajoute un diagramme de séquence adapté à la sauvegarde et à la restauration.

### 4.12. Diagrammes UML

Intègre les diagrammes pertinents dans les sections qu'ils expliquent, plutôt que de les répéter dans une section séparée :

- Diagramme de classes général de l'architecture.
- Diagrammes de classes ciblés si le diagramme général est trop chargé.
- Diagramme d'états de la balise.
- Diagramme de séquence d'une transmission.
- Diagramme de séquence d'une commande.
- Diagramme de séquence de sauvegarde et de restauration.
- Diagramme de cas d'utilisation.

Utilise PlantUML de préférence. Vérifie les noms, relations, multiplicités, états, transitions et messages à partir du code. N'ajoute pas de relations imaginaires.

Chaque diagramme doit être lisible, accompagné d'une légende et d'une explication courte : ce qu'il représente, comment le lire et quelle décision de conception il permet de comprendre.

Si l'insertion d'images dans Google Docs n'est pas possible avec les outils disponibles, conserve les sources PlantUML dans une annexe du document ou des fichiers de documentation et indique explicitement les diagrammes restant à insérer. N'annonce pas qu'une image a été insérée si ce n'est pas le cas.

### 4.13. Tests et validation

Analyse les tests existants. Explique leur rôle, ce qu'ils vérifient et comment les exécuter.

Présente un tableau : Fonctionnalité | Scénario de test | Résultat attendu | Résultat constaté | Statut.

Couvre les exigences du sujet : plusieurs balises et satellites simultanément, diversité des déplacements, plusieurs instruments, collecte et stockage de différentes mesures, conditions de communication, transfert, langage de commandes, sauvegarde et reprise après arrêt complet.

Distingue tests automatisés, tests manuels, tests réellement exécutés et scénarios proposés mais non vérifiés. Si l'environnement le permet, exécute les tests existants sans modifier le code source. Ne prétends jamais qu'un test passe sans résultat d'exécution.

Ajoute une matrice synthétique de conformité au sujet : Exigence | Implémentation (classes ou fichiers) | Statut | Limites éventuelles.

### 4.14. Évolutivité et limites

Explique comment ajouter un nouveau déplacement, un nouvel instrument, une nouvelle mesure, une nouvelle commande ou une nouvelle visualisation, ainsi que la possibilité de faire évoluer la persistance.

Pour chaque exemple, indique les classes à ajouter ou à modifier et les éventuelles difficultés. Évalue les avantages et les limites de l'architecture existante sans chercher à embellir la réalisation.

### 4.15. Conclusion

Résume les objectifs atteints, les principaux choix de conception, les limites et les améliorations possibles. Reste concis et fidèle à l'état réel du projet.

## 5. Annexe pédagogique : préparation à la soutenance

Cette partie doit être clairement séparée du rapport universitaire afin que nous puissions la retirer avant le rendu si nécessaire.

Pour chaque grande partie du projet, fournis :

- Une explication très simple, comme si tu nous expliquais le code pour la première fois.
- Les classes, méthodes et fichiers à connaître en priorité.
- Un exemple concret d'exécution, étape par étape.
- Les choix techniques que nous devons savoir justifier.
- Des questions probables du professeur et des réponses courtes, naturelles, exactes et faciles à donner à l'oral.
- Les éventuels pièges : ce que nous ne devons pas affirmer si le code ne le confirme pas.

Prépare notamment les questions suivantes et adapte les réponses à notre implémentation :

1. Quel est le but de votre application ?
2. Comment démarre la simulation ?
3. Pourquoi cette architecture et cette séparation en packages ?
4. Pourquoi utiliser une interface plutôt qu'une classe concrète ?
5. Pourquoi choisir la composition ou l'héritage dans ce cas précis ?
6. Quels design patterns avez-vous utilisés et pourquoi ?
7. Comment les satellites et les balises évoluent-ils dans le temps ?
8. Comment fonctionne le cycle de vie d'une balise ?
9. Comment une balise sait-elle qu'elle doit remonter ?
10. Quand une communication avec un satellite devient-elle possible ?
11. Que deviennent les données après le transfert ?
12. Comment ajouter un nouveau déplacement ou un nouvel instrument ?
13. Comment le modèle communique-t-il avec l'interface graphique ?
14. Quelle est la différence entre syntaxe abstraite et syntaxe concrète ?
15. Comment une commande saisie par l'utilisateur devient-elle une action ?
16. Comment ajouter une nouvelle commande ?
17. Quelle est la différence entre sauvegarder la configuration et sauvegarder l'état courant ?
18. Comment les références entre objets sont-elles restaurées ?
19. Que se passe-t-il si la sauvegarde intervient pendant un transfert ?
20. Comment démontrez-vous que la simulation reprend après un arrêt complet ?
21. Quels tests vérifient ces comportements ?
22. Quelles sont les limites de votre conception ?
23. Que modifieriez-vous si vous deviez recommencer ?

Ajoute des questions spécifiques au code, notamment sur les méthodes importantes, les relations UML et les cas limites. Ne donne pas seulement des définitions générales : relie chaque réponse à notre réalisation.

Pour les futures questions du professeur que je te transmettrai, examine les parties concernées du code avant de répondre. Donne une explication pédagogique, une réponse orale courte et les références aux classes et méthodes. Complète l'annexe Google Docs uniquement lorsque je te demande de le faire.

Termine cette annexe par une fiche de révision synthétique et une liste des fichiers à étudier en priorité, avec leur rôle et les notions à maîtriser.

## 6. Rédaction et mise en forme dans Google Docs

Utilise `gwscli` pour écrire dans le document désigné dans `AGENTS.md`. Si aucun lien n'est renseigné, demande-le. Vérifie les commandes et options disponibles à partir de l'aide et des compétences installées. Ne suppose pas qu'une commande existe.

Le résultat doit être un véritable rapport universitaire, pas du Markdown brut collé dans Google Docs.

Utilise les fonctionnalités de mise en forme disponibles :

- Une page de garde sobre avec le titre du projet, le niveau d'études et des champs à compléter pour les auteurs et l'année universitaire si ces informations ne sont pas connues.
- Des styles de titres et sous-titres hiérarchisés.
- Une numérotation cohérente des sections.
- Une table des matières si possible.
- Une typographie homogène, des marges et espacements cohérents.
- Des tableaux lisibles, des paragraphes courts et des mots importants en gras.
- Des extraits de code courts avec une police à chasse fixe si possible.
- Des diagrammes et leurs légendes.
- Une séparation claire entre le rapport et l'annexe de révision.

Évite les emojis, les décorations excessives, les longs blocs de texte et les marques de syntaxe Markdown visibles lorsque de vrais styles Google Docs peuvent être appliqués.

Travaille section par section. Relis le document avant chaque mise à jour importante pour éviter les doublons et préserver le contenu existant. Vérifie ensuite que les sections et la mise en forme ont bien été enregistrées. Si un mécanisme de contrôle de révision est disponible, utilise-le pour éviter d'écraser les modifications des autres membres du groupe.

## 7. Contraintes et vérification finale

- Ne modifie pas le code source, les tests existants ni le fonctionnement de l'application.
- Ne crée pas de fonctionnalités supplémentaires pendant cette mission.
- Ne supprime pas les informations pertinentes déjà présentes dans Google Docs.
- N'écris que dans le document explicitement désigné pour cette tâche.
- Ne divulgue jamais de secrets, de jetons d'authentification ou de fichiers de credentials.
- Ne publie pas le document ni les diagrammes sur un service externe et ne change pas les autorisations de partage.
- Ne te limite pas à proposer un plan dans le chat : rédige effectivement le rapport dans Google Docs.
- Si Google Docs est inaccessible, explique le problème et rédige les sections dans `docs/rapport-technique.md` comme solution de secours. Ne prétends pas avoir modifié le document distant.

À la fin de la mission, indique dans le chat :

1. Les sections réellement rédigées dans Google Docs.
2. Les diagrammes intégrés et ceux restant à insérer.
3. Les fonctionnalités manquantes ou partielles par rapport au sujet.
4. Les tests exécutés et leurs résultats, ainsi que les tests non vérifiés.
5. Les difficultés techniques éventuelles.
6. Les classes et les notions à réviser en priorité avant la soutenance.

Notre priorité absolue est de comprendre le projet. Une documentation simple, exacte et facile à défendre devant le professeur est préférable à une documentation impressionnante mais difficile à expliquer.
