# TP DevOps — Intégration Slack avec Jenkins

- **Étudiant** : Chafiq Mouyah
- **Branche** : `SlackPipeLine-ChafiqMouyah`
- **Dépôt GitHub** : https://github.com/chafiq4/tp-devops-cicd

---

## 1. Présentation du projet

Application Java Maven (`com.emsi:tp-devops-app:1.0-SNAPSHOT`, Java 17, JUnit 4.13.2) intégrée dans un pipeline CI/CD Jenkins exécuté via un agent Docker (`maven:3.9.6-eclipse-temurin-17`) :

1. **1. Clone** : Envoi d'une notification de démarrage sur Slack puis récupération du code source (`checkout scm`).
2. **2. Build & Test** : Compilation Maven et exécution des tests unitaires (`mvn clean package`).
3. **3. Analyse Qualité SonarQube** : Analyse statique du code avec SonarQube (`mvn sonar:sonar`).
4. **Post-actions Slack** : Envoi automatique du statut final (`success`, `failure`, `unstable`) sur le canal Slack configuré via le plugin **Slack Notification** (`slackSend`).

---

## 2. Prérequis de configuration dans Jenkins

1. Installer le plugin **Slack Notification** dans *Manage Jenkins → Plugins*.
2. Créer une application Slack avec les permissions `chat:write` (Bot User OAuth Token) et l'ajouter au canal cible (`/invite @Jenkins`).
3. Ajouter le token en tant que **Secret text** dans *Manage Jenkins → Credentials*.
4. Configurer la section **Slack** dans *Manage Jenkins → System* (Workspace, Credential, Default channel).
5. Configurer le job Jenkins pour pointer sur la branche `SlackPipeLine-ChafiqMouyah`.

---

## 3. Captures d'exécution du Pipeline

> *Remplacez les images dans le dossier `screenshots/` après avoir exécuté le pipeline dans Jenkins.*

### 3.1 Vue des étapes du pipeline (Stage View / Blue Ocean)
![Vue des étapes Jenkins](screenshots/jenkins-stage-view.png)

### 3.2 Sortie console Jenkins (Exécution & envoi Slack)
![Console Output Jenkins](screenshots/jenkins-console-slack.png)

### 3.3 Notifications reçues dans Slack
![Notifications Slack](screenshots/slack-notification.png)
