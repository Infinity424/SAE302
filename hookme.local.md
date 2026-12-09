# HookMe : résumé du projet (SAE 302, sujet 1 cyber)

> Document de synthèse. Sert de contexte de travail (peut être copié dans un fichier non versionné pour Claude Code).

## 1. Le projet en bref

- **Sujet** : SAE 302 « Développer des applications communicantes », sujet 1 Cybersécurité : simulateur de sensibilisation au phishing.
- **Appli** : HookMe, application Android (Java, Android Studio), inspirée de TryHackMe : cours, quiz, mini-jeu pour apprendre à reconnaître et à se défendre contre le phishing.
- **Équipe** : binôme. Niveau de départ : un peu de Java, aucune expérience Android.
- **Calendrier** : début 02/12, 30 h de projet, restitution le 3/02 (10 min de présentation + 5 min de questions, présence obligatoire sur tout le créneau).
- **Livrables** : application, document de conception (en début de projet), guide utilisateur avec captures (en fin de projet), présentation.
- **Règle** : toute ressemblance de code entre groupes est pénalisée. À la restitution il faut **expliquer ses choix**, pas seulement montrer le résultat.

### Contraintes techniques du sujet
- Plusieurs activités, données passées par **Intent**.
- Base de données locale (**SQLite / Room**) : réponses et score enregistrés.
- Gestion des erreurs et des cas limites : saisie, données absentes, **erreurs réseau**.
- Liste des scénarios déjà réalisés.

## 2. Environnement et outils

- OS : Parrot (Linux). Android Studio, projet dans `~/StudioProjects/SAE302`, package `com.sae302.hookme`.
- Template : Empty Views Activity (Java).
- Claude Code (CLI + plugin « Claude Code [Beta] » d'Anthropic PBC), lancé depuis la racine du projet. Modèle plus léger (`/model`) pour économiser le quota.
- Le contexte pour Claude Code va dans un fichier **non commité** (`CLAUDE.local.md`, ajouté à `.git/info/exclude`), car l'enseignant a accès au dépôt entier. Le document de conception, lui, reste dans le dépôt.
- Règles avec Claude Code : lui demander d'expliquer ce qu'il change, relire les diffs, ne jamais le laisser pousser ou committer sans demande, désactiver l'auto mode tant qu'on débute.

## 3. Navigation et écrans (d'après les croquis)

- **Accueil (MainActivity)** : logo et nom, paragraphe sur le phishing, boutons Cours 1, Cours 2, etc., bouton mini-jeu, bouton Profil. À la première ouverture, saisie d'un pseudo (stocké en `SharedPreferences`).
- **Cours** : un bloc par notion (notion 1, 2, 3, 4…) et un bouton Exam en bas. Une notion validée devient **verte**. La notion N+1 est **débloquée** quand la notion N est validée à 100 %.
- **Notion** : petits paragraphes de cours, puis questions sur le cours en bas de page. 100 % = notion validée.
- **Exam** : questions uniquement, sur tout le cours.
- **Profil** : pseudo, graphique (cours validés si l'exam est fini, sinon pourcentage de notions validées), score du mini-jeu.
- **Mini-jeu** : exemples de mail / SMS / QR code (image). Le joueur dit si c'est légitime ou non ; si c'est du phishing, il coche ce qui cloche parmi plusieurs propositions. Chaque question rapporte des points, le score total est affiché au profil.
- **Bouton retour** sur chaque page (`finish()`, pas un nouvel Intent).

### Liste des activités
`MainActivity` (activity_main), `ProfilActivity`, `CoursActivity` (le code actuel utilise `CourseActivity` : harmoniser les noms), `Notion1Activity` à `Notion4Activity`, `ExamActivity`, `JeuActivity`.

## 4. Décision : une activité par notion

**Choix actuel : plusieurs activités de notion (`notion1` à `notion4`), pas une seule activité générique.** Raison : plus simple à mettre en place avec la base de données (chaque écran sait quelle notion il représente, sans lecture d'un `notion_id` reçu par Intent).

Conséquences à connaître :
- Chaque activité a son layout (`activity_notion1.xml`…) et connaît son `notion_id` en constante.
- Le schéma de base de données ne change pas : les tables restent les mêmes.
- Risque : du code **dupliqué** quatre fois (affichage du cours, validation des réponses, calcul du score). Pour l'éviter : une classe de base commune (par exemple `BaseNotionActivity`) qui porte la logique partagée, chaque `NotionXActivity` ne fournissant que son identifiant et son layout.
- Ajouter une notion = ajouter une activité, un layout, une entrée au manifeste et un bouton dans le cours. Choisir dès maintenant le **nombre de notions** pour ne pas se disperser.
- À mettre à jour dans le doc de conception : section 2.1 (déjà cohérente) et section 4.1 (l'Intent Cours → NotionX n'a plus besoin de `notion_id`).

## 5. Modèle de données (Room)

Principe : séparer le **contenu** (écrit par l'équipe, chargé depuis des JSON dans `assets/` au premier lancement) de la **progression** (ce que fait le joueur).

### Contenu (statique)
- `course` : id, titre, ordre.
- `notion` : id, course_id, titre, contenu, ordre.
- `question` : id, course_id, notion_id (null = question d'examen), enonce, explication.
- `answer_option` : id, question_id, texte, est_correcte.
- `jeu_question` : id, type (MAIL / SMS / QR), image, points, explication.
- `jeu_option` : id, jeu_question_id, texte, est_correcte (case qui doit être cochée).

### Progression (dynamique)
- `notion_progress` : notion_id, meilleur_score, validee, date.
- `exam_result` : id, course_id, score, total, date.
- `jeu_partie` : id, score, score_max, date.
- `jeu_reponse` : id, partie_id, jeu_question_id, points_obtenus.

### Règles
- Notion validée si meilleur_score == nombre de questions.
- Déblocage calculé à l'affichage (rien à stocker).
- Mini-jeu : une question rapporte ses points si toutes les bonnes cases sont cochées et aucune mauvaise, sinon 0.
- Score du profil : somme issue de la base. Le profil **relit la base** dans `onResume()`.
- Pseudo : `SharedPreferences`.

## 6. Données échangées (Intents)

Les Intents ne transportent que des **identifiants**, jamais des objets. Les résultats passent par la base.

| Origine | Destination | Extras |
| :-- | :-- | :-- |
| Main | Cours | `course_id` |
| Main | Jeu / Profil | aucun |
| Cours | NotionX | `course_id` (+ `notion_id` si utile) |
| Cours | Exam | `course_id` |

À supprimer du doc de conception : les flux « notionX → profil » et « exam → profil » (le profil lit la base ; le retour se fait par le bouton retour).

## 7. Git et GitHub

- Dépôt `SAE302` sur GitHub (propriétaire : Infinity424). `frmenguy` doit être ajouté comme collaborateur (obligatoire) ainsi que le binôme.
- Branches : `main` stable, `dev` pour le travail courant, éventuellement `feature/xxx` par fonctionnalité. On ne pousse jamais directement sur `main` : pull request `dev` → `main` quand l'appli se lance et que la fonctionnalité marche.
- Commandes utiles : `git add -A`, `git commit -m "..."`, `git push -u origin dev` (première fois), `git fetch` + `git switch dev` pour récupérer la branche côté collègue, `git log dev..main --oneline` pour vérifier qu'aucun commit n'est oublié.
- Authentification : jeton d'accès personnel (classic, portée `repo`) ou clé SSH. Le mot de passe du compte ne fonctionne plus. **Ne jamais** coller un jeton dans un fichier du projet, un chat ou Claude Code.
- Tags à poser sur `main` (puis `git push --tags`) :

| Tag | Contenu |
| :-- | :-- |
| 0.0.1 | Squelette de navigation entre les écrans |
| 0.0.2 | Room + chargement des JSON |
| 0.1.0 | Cours, notions, déblocage |
| 0.2.0 | Mini-jeu + profil |
| 1.0.0 | Application complète |

- `.gitignore` : pas de `local.properties`, `build/`, `.gradle/`. Les dossiers bruns dans Android Studio sont des fichiers générés, normal.

## 8. Plan de développement

1. **Squelette de navigation** : activités vides, boutons, Intents, retour. Un `TextView` par écran pour vérifier où on est.
2. **Room** sans interface : dépendances (en Java : `annotationProcessor`, pas `ksp`), entités, DAO, `AppDatabase`, requêtes hors thread principal.
3. **Chargement des JSON** au premier lancement (prévoir le cas base déjà remplie). Commencer avec 1 cours et 2 notions.
4. **Écran Cours** avec déblocage.
5. **Écrans de notion** : texte, questions, calcul du score, écriture dans `notion_progress`, retour au cours avec bouton vert.
6. **Exam**, puis **mini-jeu**, puis **profil** (graphique).
7. **Erreurs et réseau**, puis finitions.

Ordre de travail retenu : relier les activités, dessiner l'interface **à la main** (Design Editor) pour comprendre, puis déléguer une partie de l'interaction à Claude Code en relisant et en se faisant expliquer le code. Un écran chacun pour limiter les conflits Git.

## 9. Gestion des erreurs (à compléter dans le doc)

- JSON absent ou invalide.
- Base vide ou non initialisée.
- Notion ou exam verrouillé.
- Mini-jeu : aucune case cochée, pas d'image.
- Réseau : vérifier la connectivité avant un chargement distant (par exemple des scénarios depuis une URL), avec repli sur le JSON local et message propre.
- Extra d'Intent manquant : valeur par défaut `-1` puis `finish()`.

## 10. À faire dans le document de conception

- Corriger la section 4 (supprimer les flux vers le profil, aligner sur 4.1).
- Remplir les sections 5 (diagramme), 6 (erreurs), 7 (versions : reprendre les tags ci-dessus).
- Renommer le fichier sans espaces (`conception.md`) et mettre à jour les chemins qui y font référence.

## 11. Points de vigilance

- Une appli simple qui marche vaut mieux qu'une grosse qui plante : peu de contenu au départ (2 cours, 5 scénarios), ajouter du contenu ensuite est du JSON.
- Garder des notes sur les décisions (pourquoi Room, pourquoi cette découpe, pourquoi une activité par notion) pour la restitution.
- Vérifier avec l'enseignant ce qui est autorisé en matière d'IA sur cette SAE.
- Pas de ressemblance de code avec l'autre groupe sur le sujet 1.
