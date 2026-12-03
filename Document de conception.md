# **Document de conception : HookMe**

## 1\. Objectif général

L’objectif de notre application HookMe est de former les utilisateurs à se prémunir contre le phishing à travers différents mini-jeux.

## 2\. Architecture fonctionnelle

### 2.1 Liste des activités :

- activity_main : page principal de notre application de formation avec explication de ce que c'est le phishing.
- activity_profil : profil du joueur avec le suivie des scores et des cours effectuer.
- activity_cours : page avec le cours sur le phishing.
- activity_notion1 : page avec la notion n°1 de phishing avec son propre test.
- activity_notion2 : page avec la notion n°2 de phishing avec son propre test.
- activity_notion3 : page avec la notion n°3 de phishing avec son propre test.
- activity_notion4 : page avec la notion n°4 de phishing avec son propre test.
- activity_exam : test global de tout le cours.
- activity_jeu : jeu pour s'entrainer a detecter le phishing.

### 2.2 Design de HookMe :

Le design aura pour principe de reprendre le style de TryHackMe, donc une application avec une introduction sur le phishing, un acces vers une page profil avec le suivit des cours/notion et le score des mini-jeu éducatif. Une page de cours sur le phishing, accessible depuis le l'accueil et le menu, et contenant differente notion a apprendre et a la fin un test. Et pour finir un acces vers des mini-jeu sur la page d'accueil pour apprendre a reconnaitre du phishing dans de vrai situation.

## 3\. Modèle de données local

Table Room :

### Contenu (statique)

Table course

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire) | INTEGER | JSON (assets/courses.json) |
| titre | TEXT | JSON (assets/courses.json) |
| ordre | INTEGER | JSON (assets/courses.json) |

Table notion

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire) | INTEGER | JSON (assets/courses.json) |
| course_id (clé étrangère → course.id) | INTEGER | JSON (assets/courses.json) |
| titre | TEXT | JSON (assets/courses.json) |
| contenu (texte du cours) | TEXT | JSON (assets/courses.json) |
| ordre | INTEGER | JSON (assets/courses.json) |

Table question

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire) | INTEGER | JSON (assets/courses.json) |
| course_id (clé étrangère → course.id) | INTEGER | JSON (assets/courses.json) |
| notion_id (clé étrangère → notion.id, `null` = question d'examen) | INTEGER (nullable) | JSON (assets/courses.json) |
| enonce | TEXT | JSON (assets/courses.json) |
| explication | TEXT | JSON (assets/courses.json) |

Table answer_option

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire) | INTEGER | JSON (assets/courses.json) |
| question_id (clé étrangère → question.id) | INTEGER | JSON (assets/courses.json) |
| texte | TEXT | JSON (assets/courses.json) |
| est_correcte | BOOLEAN | JSON (assets/courses.json) |

Table jeu_question (une question du mini-jeu = une image de mail, de SMS ou de QR code)

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire) | INTEGER | JSON (assets/jeu.json) |
| type (MAIL / SMS / QR) | TEXT | JSON (assets/jeu.json) |
| image (nom du fichier image dans les ressources) | TEXT | JSON (assets/jeu.json) |
| points (points rapportés par la question) | INTEGER | JSON (assets/jeu.json) |
| explication (affichée après la validation) | TEXT | JSON (assets/jeu.json) |

Table jeu_option (les cases à cocher d'une question)

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire) | INTEGER | JSON (assets/jeu.json) |
| jeu_question_id (clé étrangère → jeu_question.id) | INTEGER | JSON (assets/jeu.json) |
| texte (ex : "L'adresse de l'expéditeur est suspecte") | TEXT | JSON (assets/jeu.json) |
| est_correcte (vrai si la case doit être cochée) | BOOLEAN | JSON (assets/jeu.json) |

Règle de score du mini-jeu : une question rapporte ses points si le joueur a coché toutes les bonnes cases et aucune mauvaise, sinon 0.

### Progression (dynamique)

Table notion_progress

| Champs | Type | Source |
| :---- | :---- | :---- |
| notion_id (clé primaire, clé étrangère → notion.id) | INTEGER | activity_notionX (au moment du test) |
| meilleur_score | INTEGER | Calculé à partir des réponses du joueur |
| validee (vrai si 100 %) | BOOLEAN | Calculé (meilleur_score == nombre de questions) |
| date | LONG (timestamp) | Horloge système |

Table exam_result

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire, auto-généré) | INTEGER | Room |
| course_id (clé étrangère → course.id) | INTEGER | Intent (depuis activity_cours) |
| score | INTEGER | Calculé à partir des réponses du joueur |
| total | INTEGER | Calculé (nombre de questions de l'examen) |
| date | LONG (timestamp) | Horloge système |

Table jeu_partie (une partie complète du mini-jeu)

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire, auto-généré) | INTEGER | Room |
| score (total de la partie, envoyé au profil) | INTEGER | Calculé (somme des points_obtenus) |
| score_max (total possible) | INTEGER | Calculé (somme des points des questions jouées) |
| date | LONG (timestamp) | Horloge système |

Table jeu_reponse (le résultat de chaque question dans une partie)

| Champs | Type | Source |
| :---- | :---- | :---- |
| id (clé primaire, auto-généré) | INTEGER | Room |
| partie_id (clé étrangère → jeu_partie.id) | INTEGER | Room |
| jeu_question_id (clé étrangère → jeu_question.id) | INTEGER | activity_jeu (question jouée) |
| points_obtenus | INTEGER | Calculé (points de la question ou 0) |


## 4\. Données échangées entre activités

| De \=\> Vers | Donnée transmises | Format |
| :---- | :---- | :---- |
| activity_notion1 => activity_profil | score_notion1 | Booléen |
| activity_notion1 => activity_cours | score_notion1 | Booléen |
| activity_notion2 => activity_profil | score_notion2 | Booléen |
| activity_notion2 => activity_cours | score_notion2 | Booléen |
| activity_notion3 => activity_profil | score_notion3 | Booléen |
| activity_notion3 => activity_cours | score_notion3 | Booléen |
| activity_notion4 => activity_profil | score_notion4 | Booléen |
| activity_notion4 => activity_cours | score_notion4 | Booléen |
| activity_exam => activity_profil | score_exam | Booléen |
| activity_exam => activity_cours | score_exam | Booléen |
| activity_jeu => activity_profil | score_jeu | int |

### 4.1 Détail des Intents

Les résultats sont enregistrés dans la base (tables de progression). Les Intents ne transportent que des identifiants ou un résultat à afficher, jamais des objets.

| Origine | Destination | Clé extra | Type | Rôle |
| :---- | :---- | :---- | :---- | :---- |
| activity_main | activity_cours | course_id | int | Ouvrir le cours choisi |
| activity_main | activity_jeu | (aucune) | | Lancer le mini-jeu |
| activity_main | activity_profil | (aucune) | | Ouvrir le profil du joueur |
| activity_cours | activity_notion1 à 4 | course_id, notion_id | int, int | Ouvrir la notion (uniquement si débloquée) |
| activity_cours | activity_exam | course_id | int | Lancer l'examen (uniquement si débloqué) |
| activity_notionX | activity_cours | notion_id, score_notionX | int, boolean | Retour au cours avec le résultat du test de la notion |
| activity_notionX | activity_profil | notion_id, score_notionX | int, boolean | Afficher le résultat dans le profil |
| activity_exam | activity_cours | course_id, score_exam | int, boolean | Retour au cours avec le résultat de l'examen |
| activity_exam | activity_profil | course_id, score_exam | int, boolean | Afficher le résultat dans le profil |
| activity_jeu | activity_profil | score_jeu, score_max_jeu | int, int | Afficher le score total de la partie (sur le total possible) |


## 5\. Diagrammes

### 5.1 Diagramme de séquence :

## 6\. Gestion des erreurs

| Situation | Comportement |
| :---- | :---- |
|  |  |
|  |  |
|  |  |

## 7\. Planification des versions

| Version  | Contenu |
| :---- | :---- |
|  |  |
|  |  |
|  |  |

## 