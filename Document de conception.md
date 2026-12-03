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

| Champs | Type | Source |
| :---- | :---- | :---- |
|  |  |  |
|  |  |  |
|  |  |  |
|  |  |  |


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