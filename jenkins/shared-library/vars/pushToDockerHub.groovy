def call(Map config) {
    def username = config.username
    def imageName = config.imageName
    def imageTag = config.imageTag
    def credentials = config.credentials
    
    sh """
        echo \$DOCKERHUB_CREDENTIALS_PSW | docker login -u \$DOCKERHUB_CREDENTIALS_USR --password-stdin
        docker push ${username}/${imageName}:${imageTag}
        docker push ${username}/${imageName}:latest
        docker logout
    """
    
    echo "Image pushed to DockerHub: ${username}/${imageName}:${imageTag}"
}
