def call(Map config) {
    def imageName = config.imageName
    def imageTag = config.imageTag
    
    sh """
        docker rmi ${imageName}:${imageTag} || true
        docker rmi ${imageName}:latest || true
    """
    
    echo "Local Docker images deleted successfully"
}
