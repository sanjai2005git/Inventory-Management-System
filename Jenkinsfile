pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'inventory-management'
        DOCKER_REGISTRY = 'docker.io'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean package -DskipTests'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Docker Build') {
            when {
                branch 'main'
            }
            steps {
                script {
                    def imageTag = "inventory-management:${env.BUILD_NUMBER}"
                    def latestTag = "inventory-management:latest"
                    
                    bat "docker build -t ${imageTag} -t ${latestTag} ."
                    
                    bat "docker tag inventory-management:${env.BUILD_NUMBER} sanjai2005git/${env.DOCKER_IMAGE}:${env.BUILD_NUMBER}"
                    bat "docker tag inventory-management:latest sanjai2005git/${env.DOCKER_IMAGE}:latest"
                }
            }
        }

        stage('Docker Push') {
            when {
                branch 'main'
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'docker-hub-credentials', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    script {
                        bat 'docker login -u %DOCKER_USER% -p %DOCKER_PASS%'
                        bat "docker push sanjai2005git/inventory-management:${env.BUILD_NUMBER}"
                        bat "docker push sanjai2005git/inventory-management:latest"
                        bat 'docker logout'
                    }
                }
            }
        }

        stage('Deploy to Staging') {
            when {
                branch 'develop'
            }
            steps {
                withCredentials([file(credentialsId: 'kubeconfig-staging', variable: 'KUBECONFIG')]) {
                    bat 'kubectl apply -f k8s/ -n staging'
                    bat 'kubectl set image deployment/inventory-management-deployment inventory-management=sanjai2005git/inventory-management:%BUILD_NUMBER% --namespace=staging'
                }
            }
        }

        stage('Deploy to Production') {
            when {
                branch 'main'
            }
            steps {
                input message: 'Deploy to Production?', ok: 'Deploy'
                withCredentials([file(credentialsId: 'kubeconfig-production', variable: 'KUBECONFIG')]) {
                    bat 'kubectl apply -f k8s/ -n production'
                    bat 'kubectl set image deployment/inventory-management-deployment inventory-management=sanjai2005git/inventory-management:%BUILD_NUMBER% --namespace=production'
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed. Check logs for details.'
        }
    }
}
