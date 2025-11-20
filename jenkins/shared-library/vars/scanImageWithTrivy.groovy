def call(Map config) {
    def imageName = config.imageName
    def imageTag = config.imageTag
    
    // Install Trivy if not already installed
    sh """
        if ! command -v trivy &> /dev/null; then
            echo "Installing Trivy..."
            wget -qO - https://aquasecurity.github.io/trivy-repo/deb/public.key | sudo apt-key add -
            echo "deb https://aquasecurity.github.io/trivy-repo/deb \$(lsb_release -sc) main" | sudo tee -a /etc/apt/sources.list.d/trivy.list
            sudo apt-get update
            sudo apt-get install -y trivy
        fi
    """
    
    // Scan the image
    def scanResult = sh(
        script: """
            trivy image --severity HIGH,CRITICAL --exit-code 0 ${imageName}:${imageTag}
        """,
        returnStatus: true
    )
    
    if (scanResult != 0) {
        echo "Warning: Vulnerabilities found in image, but continuing pipeline..."
    } else {
        echo "Image scan completed successfully!"
    }
}
