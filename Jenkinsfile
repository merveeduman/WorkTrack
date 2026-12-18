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
                    echo 'Spring Boot testleri PostgreSQL CI veritabaninda calistiriliyor...'

                    withEnv([
                        'SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/worktrack_ci',
                        'SPRING_DATASOURCE_USERNAME=worktrack_ci'
                    ]) {
                        sh '''
                            chmod +x mvnw
                            export SPRING_DATASOURCE_PASSWORD="$CI_POSTGRES_PASSWORD"
                            ./mvnw clean test
                        '''
                    }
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
