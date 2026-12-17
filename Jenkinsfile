pipeline {
    agent {
        label 'worktrack-agent'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'GitHub reposu aliniyor...'
                checkout scm
            }
        }

        stage('Backend Tests') {
            steps {
                dir('worktrack') {
                    echo 'Spring Boot testleri calistiriliyor...'
                    sh 'chmod +x mvnw'
                    sh './mvnw clean test'
                }
            }
        }

        stage('Frontend Build') {
            steps {
                dir('worktrack-frontend') {
                    echo 'React frontend derleniyor...'
                    sh 'npm ci'
                    sh 'npm run build'
                }
            }
        }
    }

    post {
        always {
            junit(
                testResults: 'worktrack/target/surefire-reports/*.xml',
                allowEmptyResults: true
            )

            archiveArtifacts(
                artifacts: 'worktrack/target/*.jar,worktrack-frontend/dist/**',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'WorkTrack CI Pipeline basariyla tamamlandi!'
        }

        failure {
            echo 'Pipeline basarisiz! Loglari kontrol edin.'
        }
    }
}
