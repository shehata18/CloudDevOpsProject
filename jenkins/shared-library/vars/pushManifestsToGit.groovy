def call(Map config) {
    def gitRepo = config.gitRepo
    def credentials = config.credentials
    def commitMessage = config.commitMessage
    
    sh """
        git config user.email "jenkins@clouddevops.com"
        git config user.name "Jenkins CI"
        git add kubernetes/deployment.yaml
        git commit -m "${commitMessage}" || echo "No changes to commit"
        git push ${gitRepo} HEAD:main || echo "Push failed or no changes"
    """
    
    echo "Manifests pushed to Git repository"
}
