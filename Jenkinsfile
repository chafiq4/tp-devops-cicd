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
                slackSend(
                    color: '#439FE0',
                    message: "🚀 *Démarrage* du pipeline *${env.JOB_NAME}* (#${env.BUILD_NUMBER}) - Branche : `${env.GIT_BRANCH ?: 'SlackPipeLine-ChafiqMouyah'}`\n🔗 <${env.BUILD_URL}|Suivre l'exécution>"
                )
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
                        mvn sonar:sonar \
                          -Dsonar.projectKey=mon-projet-devops \
                          -Dsonar.projectName="Mon Projet DevOps"
                    '''
                }
            }
        }
    }

    post {
        success {
            slackSend(
                color: 'good',
                message: "✅ *SUCCÈS* : Le pipeline *${env.JOB_NAME}* (#${env.BUILD_NUMBER}) a réussi !\n• Branche : `${env.GIT_BRANCH ?: 'SlackPipeLine-ChafiqMouyah'}`\n• Build, Tests JUnit et Analyse SonarQube validés.\n🔗 <${env.BUILD_URL}|Voir le build dans Jenkins>"
            )
        }
        failure {
            slackSend(
                color: 'danger',
                message: "❌ *ÉCHEC* : Le pipeline *${env.JOB_NAME}* (#${env.BUILD_NUMBER}) a échoué.\n• Branche : `${env.GIT_BRANCH ?: 'SlackPipeLine-ChafiqMouyah'}`\n🔗 <${env.BUILD_URL}|Consulter les logs>"
            )
        }
        unstable {
            slackSend(
                color: 'warning',
                message: "⚠️ *INSTABLE* : Le pipeline *${env.JOB_NAME}* (#${env.BUILD_NUMBER}) est instable.\n🔗 <${env.BUILD_URL}|Voir les détails>"
            )
        }
    }
}
