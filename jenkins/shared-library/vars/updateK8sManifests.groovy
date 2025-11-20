def call(Map config) {
    def imageName = config.imageName
    def imageTag = config.imageTag
    def manifestPath = config.manifestPath
    
    sh """
        sed -i 's|image:.*|image: ${imageName}:${imageTag}|g' ${manifestPath}
    """
    
    echo "Kubernetes manifests updated with new image tag: ${imageTag}"
}
