# Rapport de TP : Analyse SAST avec SonarQube et Pipeline CI Jenkins

- **Auteur** : Chafiq Mouyah
- **Dépôt GitHub** : https://github.com/chafiq4/tp-devops-cicd
- **Branche** : `SonarQubePipeLine-ChafiqMouyah`
- **Date** : Décembre 2026

---

## 1. Introduction

L'objectif de ce travail pratique est d'intégrer une étape d'analyse statique de sécurité (**SAST**) dans un pipeline d'intégration continue (**CI**) afin de détecter automatiquement les vulnérabilités de sécurité et les mauvaises pratiques de développement avant la mise en production.

---

## 2. Mise en place de l'environnement Docker

L'infrastructure a été déployée avec Docker Compose (`docker-compose.yml`) sur un réseau bridge dédié `tp-devops-cicd_cicd-net` :
- **Jenkins LTS** (`jenkins-ci`, port `8080`) avec le socket Docker monté (`/var/run/docker.sock`) et le client `docker-cli` installé pour exécuter les agents Docker du pipeline.
- **SonarQube Community LTS 9.9.8** (`sonarqube-ci`, port `9000`) configuré avec un jeton d'authentification (`sonar-token`) enregistré dans les identifiants Jenkins.

---

## 3. Projet vulnérable et vérification de la compilation

Pour simuler un projet réaliste tout en garantissant une compilation sans erreur :
- Le projet Maven `com.emsi:tp-devops-app` (Java 17, JUnit 4.13.2) compile avec succès (`mvn clean package` → `BUILD SUCCESS`).
- Les 3 tests unitaires (`testAddition`, `testRenderWelcomePage`, `testHashPasswordWeak`) passent sans échec.
- La classe `VulnerableService.java` regroupe plusieurs vulnérabilités intentionnelles :
  - **Identifiant codé en dur** (`DB_PASSWORD = "SuperSecretPassword123!"`)
  - **Injection SQL** via concaténation dans `Statement.executeQuery`
  - **XSS** via construction HTML non échappée
  - **Injection de commande OS** via `Runtime.getRuntime().exec`
  - **Traversée de chemin** sans canonisation
  - **Hachage faible MD5** et **PRNG `java.util.Random`**
  - **Mauvaises pratiques** (`catch` silencieux, `System.out.println` dans `App.java`)

---

## 4. Intégration dans le pipeline Jenkins

Le script `Jenkinsfile` déclare trois étapes principales dans un agent Docker `maven:3.9.6-eclipse-temurin-17` :
1. **`1. Clone`** : récupération de la branche `SonarQubePipeLine-ChafiqMouyah`.
2. **`2. Build & Test`** : exécution de `mvn clean package`.
3. **`3. Analyse SAST SonarQube`** : envoi du code compilé et des métadonnées au serveur `http://sonarqube:9000` via `withSonarQubeEnv('SonarQube')`.

Lors du **Build #11**, toutes les étapes se sont terminées avec succès (`Finished: SUCCESS` en **45 secondes**).

---

## 5. Résultats de l'analyse SAST SonarQube

L'analyse du projet `TP DevOps SAST - Chafiq Mouyah` (`mon-projet-devops`) a remonté les indicateurs suivants dans SonarQube :

- **Security (Note `E`)** : **1 Vulnérabilité Blocker** détectée dans `VulnerableService.java` (ligne 33 : mot de passe codé en dur — *CWE / OWASP A2*).
- **Security Review (Note `E`)** : **3 Security Hotspots** (0,0 % révisés) correspondant à l'utilisation de l'algorithme faible **MD5**, à l'exécution de commande système (**Command Injection**) et à l'usage de **`java.util.Random`**.
- **Maintainability (Note `A`)** : **1 Code Smell Major** dans `App.java` (ligne 12 : remplacement de `System.out` par un logger).
- **Reliability (Note `A`)** : **0 Bug** et **3 tests unitaires** validés.

---

## 6. Conclusion et remédiations recommandées

L'intégration de SonarQube dans Jenkins permet d'automatiser la détection des failles critiques dès chaque commit. Pour sécuriser le code, les corrections suivantes devraient être appliquées :
1. Externaliser les secrets dans des variables d'environnement ou un gestionnaire de secrets (Vault / Jenkins Credentials).
2. Utiliser des requêtes préparées (`PreparedStatement`) contre l'injection SQL et `ProcessBuilder` avec arguments séparés contre l'injection de commandes.
3. Échapper les sorties HTML contre le XSS, remplacer `MD5` par `BCrypt`/`Argon2` et `Random` par `SecureRandom`.
4. Utiliser un framework de journalisation (`SLF4J`/`Logback`) à la place de `System.out.println`.
