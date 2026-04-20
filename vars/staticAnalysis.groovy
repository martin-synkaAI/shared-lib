// ============================================================================
// staticAnalysis.groovy — Extract and archive static analysis report
// ============================================================================
// Called as: staticAnalysis(image: 'mathlib')
//
// This checks for MISRA C/C++ compliance, CERT C violations,
// and other code quality issues — similar to what C-STAT does for customers.
// ============================================================================

def call(Map config = [:]) {
    def image = config.image ?: 'app'
    def buildNumber = env.BUILD_NUMBER
    def containerId = "analysis-${image}-${buildNumber}"

    echo "╔══════════════════════════════════════════╗"
    echo "║  SHARED LIB: Static analysis report      "
    echo "╚══════════════════════════════════════════╝"

    sh """
        docker create --name ${containerId} ${image}:builder-${buildNumber}
        docker cp ${containerId}:/app/build/cppcheck-report.xml cppcheck-report.xml
        docker rm ${containerId}
    """

    // Archive the report so it's downloadable from the Jenkins build page
    archiveArtifacts artifacts: 'cppcheck-report.xml', allowEmptyArchive: true

    echo "Static analysis report archived"
}