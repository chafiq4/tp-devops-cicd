pipeline {
    agent {
        docker {
            image 'maven:3.9.6-eclipse-temurin-17'
            args '-v /root/.m2:/root/.m2 --network tp-devops-cicd_cicd-net'
        }
    }

    stages {
        stage('1. Clone') {
            steps {
                checkout scm
            }
        }

        stage('2. Build & Test') {
            steps {
                sh 'mvn clean package'
            }
        }

        stage('3. Analyse SAST SonarQube') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                          -Dsonar.projectKey=mon-projet-devops \
                          -Dsonar.projectName="TP DevOps SAST - Chafiq Mouyah"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline terminé avec succès ! Consultez le rapport SonarQube : http://localhost:9000/dashboard?id=mon-projet-devops'
        }
        failure {
            echo 'Échec du pipeline CI/CD.'
        }
    }
}
