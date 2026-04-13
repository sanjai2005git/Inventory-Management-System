pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'inventory-management'
        DOCKER_REGISTRY = 'docker.io'
        DOCKER_REGISTRY_CREDS = credentials('docker-hub-credentials')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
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
                    def imageTag = "${env.DOCKER_REGISTRY_CREDS_USR}/${env.DOCKER_IMAGE}:${env.BUILD_NUMBER}"
                    def latestTag = "${env.DOCKER_REGISTRY_CREDS_USR}/${env.DOCKER_IMAGE}:latest"
                    
                    docker.build(imageTag, "-t ${imageTag} -t ${latestTag} .")
                    
                    sh "echo \${DOCKER_REGISTRY_CREDS_PSW} | docker login -u ${env.DOCKER_REGISTRY_CREDS_USR} --password-stdin"
                    sh "docker push ${imageTag}"
                    sh "docker push ${latestTag}"
                }
            }
        }

        stage('Deploy to Staging') {
            when {
                branch 'develop'
            }
            steps {
                withCredentials([file(credentialsId: 'kubeconfig-staging', variable: 'KUBECONFIG')]) {
                    sh 'kubectl apply -f k8s/ -n staging'
                    sh 'kubectl set image deployment/inventory-management-deployment inventory-management=${DOCKER_REGISTRY_CREDS_USR}/${env.DOCKER_IMAGE}:${BUILD_NUMBER} --namespace=staging'
                    sh 'kubectl rollout status deployment/inventory-management-deployment -n staging'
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
                    sh 'kubectl apply -f k8s/ -n production'
                    sh 'kubectl set image deployment/inventory-management-deployment inventory-management=${DOCKER_REGISTRY_CREDS_USR}/${env.DOCKER_IMAGE}:${BUILD_NUMBER} --namespace=production'
                    sh 'kubectl rollout status deployment/inventory-management-deployment -n production'
                }
            }
        }
    }

    post {
        always {
            cleanWs()
        }
        failure {
            emailext subject: "Jenkins Build Failed: ${env.JOB_NAME}",
                     body: "Build ${env.BUILD_NUMBER} failed. Check console output.",
                     to: 'admin@example.com'
        }
        success {
            emailext subject: "Jenkins Build Success: ${env.JOB_NAME}",
                     body: "Build ${env.BUILD_NUMBER} succeeded!",
                     to: 'admin@example.com'
        }
    }
}
