# TP DevOps — Analyse SAST avec SonarQube & Pipeline CI Jenkins

- **Étudiant** : Chafiq Mouyah
- **Branche** : `SonarQubePipeLine-ChafiqMouyah`
- **Dépôt GitHub** : https://github.com/chafiq4/tp-devops-cicd

---

## 1. Objectif du TP

Mettre en place une analyse statique de sécurité (**SAST** — *Static Application Security Testing*) avec **SonarQube** (déployé via Docker) sur un projet Java/Maven contenant des vulnérabilités intentionnelles, et intégrer cette analyse dans un pipeline CI **Jenkins**.

---

## 2. Architecture & Infrastructure Docker

L'environnement CI/CD repose sur [docker-compose.yml](docker-compose.yml) avec deux services connectés au réseau `cicd-net` :
- **Jenkins** (`jenkins/jenkins:lts`) sur le port `8080`
- **SonarQube** (`sonarqube:lts-community`, v9.9.8) sur le port `9000`

---

## 3. Vulnérabilités intentionnelles implémentées

Le projet (`com.emsi:tp-devops-app:1.0-SNAPSHOT`, Java 17, JUnit 4.13.2) compile sans erreur (`mvn clean package`, 3 tests unitaires passés) et inclut dans [`VulnerableService.java`](src/main/java/com/emsi/VulnerableService.java) et [`App.java`](src/main/java/com/emsi/App.java) plusieurs vulnérabilités et mauvaises pratiques :

| Catégorie | CWE / OWASP | Localisation | Description |
| :--- | :--- | :--- | :--- |
| **Identifiants codés en dur** | CWE-798 / OWASP A2 | `VulnerableService.java` | Mot de passe DB `SuperSecretPassword123!` en clair |
| **Injection SQL (SQLi)** | CWE-89 / OWASP A3 | `VulnerableService.java` | Concaténation directe dans `Statement.executeQuery(...)` |
| **Cross-Site Scripting (XSS)** | CWE-79 / OWASP A3 | `VulnerableService.java` | Retour HTML non échappé dans `renderWelcomePage` |
| **Injection de commande OS** | CWE-78 / OWASP A3 | `VulnerableService.java` | Appel `Runtime.getRuntime().exec("ping -c 1 " + host)` |
| **Traversée de chemin** | CWE-22 | `VulnerableService.java` | Accès fichier sans validation (`getUploadedFile`) |
| **Cryptographie faible (MD5)** | CWE-327 | `VulnerableService.java` | Hachage via `MessageDigest.getInstance("MD5")` |
| **PRNG non sécurisé** | CWE-330 | `VulnerableService.java` | Génération de jeton via `java.util.Random` |
| **Mauvaises pratiques** | Code Smell | `App.java` / `VulnerableService.java` | Utilisation de `System.out.println` et bloc `catch` vide |

---

## 4. Pipeline CI Jenkins (`Jenkinsfile`)

Le fichier [`Jenkinsfile`](Jenkinsfile) exécute le pipeline dans un conteneur Docker `maven:3.9.6-eclipse-temurin-17` sur le réseau `tp-devops-cicd_cicd-net` :

1. **1. Clone** : Récupération du code source depuis la branche `SonarQubePipeLine-ChafiqMouyah` (`checkout scm`).
2. **2. Build & Test** : Compilation et exécution des tests unitaires JUnit (`mvn clean package`).
3. **3. Analyse SAST SonarQube** : Exécution du scanner Maven SonarQube via `withSonarQubeEnv('SonarQube')` (`mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=mon-projet-devops`).

---

## 5. Captures d'exécution du Pipeline & Résultats SonarQube

### 5.1 Vue des étapes du pipeline Jenkins (Build #11 — `SUCCESS` en 45s)
![Vue des étapes Jenkins](screenshots/jenkins-stage-view.png)

### 5.2 Sortie console Jenkins (Build Maven & `ANALYSIS SUCCESSFUL`)
![Console Output Jenkins](screenshots/jenkins-console-sonarqube.png)

### 5.3 Tableau de bord SonarQube (`mon-projet-devops`)
![Tableau de bord SonarQube](screenshots/sonarqube-dashboard.png)

### 5.4 Détail des vulnérabilités et anomalies détectées dans SonarQube
![Issues SonarQube](screenshots/sonarqube-issues.png)
