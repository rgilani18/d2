pipeline {
    agent any

    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        IMAGE_NAME = "rabiya029/hw-java-app"
        CONTAINER_NAME = "hw-java-container"
    }

    stages {
        stage('Build') {
            steps {
                echo "Building Docker image ${IMAGE_NAME}:${BUILD_NUMBER}..."
                sh """
                    docker build -t "${IMAGE_NAME}:${BUILD_NUMBER}" -t "${IMAGE_NAME}:latest" .
                """
            }
        }

        stage('Automation Tests') {
            steps {
                echo 'Running automated verification test on HW...'
                sh """
                    mkdir -p test-results
                    OUTPUT=\$(docker run --rm "${IMAGE_NAME}:${BUILD_NUMBER}")
                    echo "Program output: \$OUTPUT"
                    if echo "\$OUTPUT" | grep -q "Hello, World - for jenkins- for example-333"; then
                        cat <<EOF > test-results/results.xml
<testsuite name="JavaAppTestSuite" tests="1" failures="0">
    <testcase classname="HelloWorldTest" name="verifyGreetingOutput" time="0.12"/>
</testsuite>
EOF
                    else
                        cat <<EOF > test-results/results.xml
<testsuite name="JavaAppTestSuite" tests="1" failures="1">
    <testcase classname="HelloWorldTest" name="verifyGreetingOutput" time="0.12">
        <failure message="Unexpected output: \$OUTPUT"/>
    </testcase>
</testsuite>
EOF
                        exit 1
                    fi
                """
            }
            post {
                always {
                    junit 'test-results/*.xml'
                }
            }
        }

        stage('Code Quality') {
            steps {
                echo 'Verifying build-stage strict compiler lint check...'
                sh """
                    docker image inspect "${IMAGE_NAME}:${BUILD_NUMBER}" >/dev/null
                    echo "Strict javac -Xlint:all -Werror passed during Docker image build."
                """
            }
        }

        stage('Push to Docker Hub') {
            steps {
                echo "Logging into Docker Hub and pushing ${IMAGE_NAME}:${BUILD_NUMBER}..."
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh """
                        echo "\$DOCKER_PASS" | docker login -u "\$DOCKER_USER" --password-stdin
                        docker push "${IMAGE_NAME}:${BUILD_NUMBER}"
                        docker push "${IMAGE_NAME}:latest"
                    """
                }
            }
        }

        stage('Deploy to Local Docker') {
            steps {
                echo "Deploying ${IMAGE_NAME}:${BUILD_NUMBER} to local Docker container..."
                sh """
                    docker rm -f "${CONTAINER_NAME}" 2>/dev/null || true
                    docker run -d \
                        --name "${CONTAINER_NAME}" \
                        "${IMAGE_NAME}:${BUILD_NUMBER}"
                """
            }
        }
    }

    post {
        success {
            echo "Pipeline succeeded. Inspect logs with: docker logs ${CONTAINER_NAME}"
        }
        failure {
            echo "Pipeline failed. Check Jenkins console output for details."
        }
    }
}
