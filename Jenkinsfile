pipeline {
    agent {
        docker {
            // Image contenant Maven (JDK 17) et Git
            image 'my-maven-git:latest'
            // Réutilise le cache Maven local entre les builds
            args '-v $HOME/.m2:/root/.m2'
        }
    }

    environment {
        REPO_URL = 'https://github.com/ahmedelmaqri/TPPipeLine-ElMaqriAhmed.git'
    }

    stages {
        stage('Checkout') {
            steps {
                // Nettoyage du workspace puis clonage du dépôt
                sh 'rm -rf * .[!.]* || true'
                sh "git clone ${REPO_URL} projet"
            }
        }

        stage('Build') {
            steps {
                dir('projet/maven') {
                    sh 'mvn -B clean compile'
                }
            }
        }

        stage('Test') {
            steps {
                dir('projet/maven') {
                    sh 'mvn -B test'
                }
            }
            post {
                always {
                    junit 'projet/maven/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                dir('projet/maven') {
                    sh 'mvn -B package -DskipTests'
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        stage('Run') {
            steps {
                dir('projet/maven') {
                    sh 'java -jar target/maven-0.0.1-SNAPSHOT.jar'
                }
            }
        }
    }

    post {
        success { echo 'Pipeline terminé avec succès.' }
        failure { echo 'Le pipeline a échoué.' }
    }
}
