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

        stage('3. Analyse Qualité SonarQube') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                          -Dsonar.projectKey=mon-projet-devops \
                          -Dsonar.projectName="Mon Projet DevOps"
                    '''
                }
            }
        }
    }
}
