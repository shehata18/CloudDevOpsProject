def call(Map config) {
    def imageName = config.imageName
    def imageTag = config.imageTag
    def dockerfilePath = config.dockerfilePath ?: 'Dockerfile'
    
    sh """
        docker build -f ${dockerfilePath} -t ${imageName}:${imageTag} .
        docker tag ${imageName}:${imageTag} ${imageName}:latest
    """
    
    echo "Docker image built successfully: ${imageName}:${imageTag}"
}
