// ===============================================================
// Jenkinsfile — CI/CD Pipeline for Student Management System
// Pipeline Stages:
//   1. Git Checkout
//   2. Maven Build
//   3. Unit Tests
//   4. Package (WAR)
//   5. Docker Build
//   6. Docker Run
//   7. Deploy to Tomcat
// ===============================================================

pipeline {

    agent any

    // =============================================
    // Environment Variables
    // =============================================
    environment {
        APP_NAME         = 'student-management-system'
        APP_VERSION      = '1.0.0'
        DOCKER_IMAGE     = "sms-app:${APP_VERSION}"
        DOCKER_CONTAINER = 'student-management-system'
        TOMCAT_URL       = 'http://localhost:8090/manager/text'
        TOMCAT_CREDS     = credentials('tomcat-manager-credentials')
        MAVEN_OPTS       = '-Xmx512m'
    }

    // =============================================
    // Tool Versions (configured in Jenkins Global Tools)
    // =============================================
    tools {
        maven 'Maven-3.9'
        jdk   'JDK-17'
    }

    // =============================================
    // Build Options
    // =============================================
    options {
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
        timestamps()
    }

    // =============================================
    // Triggers
    // =============================================
    triggers {
        pollSCM('H/5 * * * *')   // Poll SCM every 5 minutes
    }

    stages {

        // ─────────────────────────────────────────
        // Stage 1: Git Checkout
        // ─────────────────────────────────────────
        stage('Git Checkout') {
            steps {
                echo '======= Stage 1: Git Checkout ======='
                checkout scm
                echo "Branch: ${env.GIT_BRANCH}"
                echo "Commit: ${env.GIT_COMMIT}"
                sh 'git log --oneline -5'
            }
        }

        // ─────────────────────────────────────────
        // Stage 2: Maven Build
        // ─────────────────────────────────────────
        stage('Maven Build') {
            steps {
                echo '======= Stage 2: Maven Build ======='
                sh '''
                    mvn clean compile \
                        -B \
                        -Dmaven.test.skip=true \
                        --no-transfer-progress
                '''
                echo 'Compilation successful!'
            }
        }

        // ─────────────────────────────────────────
        // Stage 3: Unit Tests
        // ─────────────────────────────────────────
        stage('Unit Tests') {
            steps {
                echo '======= Stage 3: Unit Tests ======='
                sh '''
                    mvn test \
                        -B \
                        --no-transfer-progress
                '''
            }
            post {
                always {
                    // Publish JUnit test results
                    junit allowEmptyResults: true,
                          testResults: 'target/surefire-reports/*.xml'
                }
                success {
                    echo 'All tests passed!'
                }
                failure {
                    echo 'Tests failed! Check reports.'
                }
            }
        }

        // ─────────────────────────────────────────
        // Stage 4: Package (WAR)
        // ─────────────────────────────────────────
        stage('Package') {
            steps {
                echo '======= Stage 4: Package ======='
                sh '''
                    mvn package \
                        -DskipTests \
                        -B \
                        --no-transfer-progress
                '''
                echo "WAR created: target/${APP_NAME}.war"
            }
            post {
                success {
                    // Archive WAR artifact
                    archiveArtifacts artifacts: 'target/*.war', fingerprint: true
                }
            }
        }

        // ─────────────────────────────────────────
        // Stage 5: Docker Build
        // ─────────────────────────────────────────
        stage('Docker Build') {
            steps {
                echo '======= Stage 5: Docker Build ======='
                sh """
                    docker build \
                        -t ${DOCKER_IMAGE} \
                        -t ${APP_NAME}:latest \
                        --build-arg BUILD_DATE=\$(date -u +%Y-%m-%dT%H:%M:%SZ) \
                        --build-arg VCS_REF=${env.GIT_COMMIT} \
                        .
                """
                sh 'docker images | grep sms-app'
                echo 'Docker image built successfully!'
            }
        }

        // ─────────────────────────────────────────
        // Stage 6: Docker Run
        // ─────────────────────────────────────────
        stage('Docker Run') {
            steps {
                echo '======= Stage 6: Docker Run ======='
                sh """
                    # Stop and remove old container if exists
                    docker stop ${DOCKER_CONTAINER} 2>/dev/null || true
                    docker rm   ${DOCKER_CONTAINER} 2>/dev/null || true

                    # Start new container
                    docker run -d \
                        --name ${DOCKER_CONTAINER} \
                        -p 8080:8080 \
                        -v sms_sqlite_data:/app/data \
                        -v sms_logs:/app/logs \
                        --restart unless-stopped \
                        ${DOCKER_IMAGE}

                    echo 'Container started: ${DOCKER_CONTAINER}'
                    docker ps | grep ${DOCKER_CONTAINER}
                """

                // Wait for app to start
                sh '''
                    echo "Waiting for application to start..."
                    sleep 30
                    curl -f http://localhost:8080/actuator/health || echo "Health check pending..."
                '''
            }
        }

        // ─────────────────────────────────────────
        // Stage 7: Deploy to Tomcat
        // ─────────────────────────────────────────
        stage('Deploy to Tomcat') {
            steps {
                echo '======= Stage 7: Deploy to Tomcat ======='
                sh """
                    # Undeploy previous version (ignore errors)
                    curl -s -u ${TOMCAT_CREDS_USR}:${TOMCAT_CREDS_PSW} \
                         "${TOMCAT_URL}/undeploy?path=/${APP_NAME}" || true

                    # Deploy new WAR
                    curl -v \
                         -u ${TOMCAT_CREDS_USR}:${TOMCAT_CREDS_PSW} \
                         --upload-file target/${APP_NAME}.war \
                         "${TOMCAT_URL}/deploy?path=/${APP_NAME}&update=true"

                    echo 'Deployed to Tomcat at: http://localhost:8090/${APP_NAME}'
                """
            }
        }

    }

    // =============================================
    // Post-Pipeline Actions
    // =============================================
    post {
        success {
            echo """
            ========================================
              BUILD SUCCESSFUL!
              App: ${APP_NAME} v${APP_VERSION}
              Docker: ${DOCKER_IMAGE}
              URL: http://localhost:8080
              Tomcat: http://localhost:8090/${APP_NAME}
            ========================================
            """
        }

        failure {
            echo """
            ========================================
              BUILD FAILED!
              Check the logs above for errors.
            ========================================
            """
        }

        always {
            // Clean workspace
            cleanWs(cleanWhenNotBuilt: false,
                    deleteDirs: true,
                    disableDeferredWipeout: true,
                    notFailBuild: true,
                    patterns: [[pattern: 'target/', type: 'INCLUDE']])
        }
    }
}
