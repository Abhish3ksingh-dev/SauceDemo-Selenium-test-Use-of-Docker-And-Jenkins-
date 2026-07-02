pipeline {
    agent any

    tools {
        maven 'Maven3'   // Configure this name in Jenkins > Global Tool Configuration
        jdk 'JDK17'      // Configure this name in Jenkins > Global Tool Configuration
    }

    stages {
        stage('Checkout') {
            steps {
                // Replace with your actual GitHub repo URL
                git branch: 'main', url: 'https://github.com/YOUR_USERNAME/saucedemo-selenium-tests.git'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Run Selenium Tests') {
            steps {
                sh 'mvn test'
            }
        }

        stage('Archive Reports') {
            steps {
                // Save TestNG results and any failure screenshots as build artifacts
                archiveArtifacts artifacts: 'test-output/**, screenshots/**', allowEmptyArchive: true
            }
        }
    }

    post {
        always {
            junit testResults: 'test-output/testng-results.xml', allowEmptyResults: true
        }
        success {
            echo 'Build succeeded - all Selenium UI tests passed.'
        }
        failure {
            echo 'Build failed - check TestNG report and screenshots for details.'
        }
    }
}
