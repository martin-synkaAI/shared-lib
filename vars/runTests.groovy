// ============================================================================
// runTests.groovy — Extract and publish test results
// ============================================================================
// Called as: runTests(image: 'mathlib')
//
// Extracts JUnit XML from the Docker builder image and publishes
// to Jenkins' test dashboard. Every team gets the same test reporting.
// ============================================================================

def call(Map config = [:]) {
    def image = config.image ?: 'app'
    def buildNumber = env.BUILD_NUMBER
    def containerId = "test-${image}-${buildNumber}"

    echo "╔══════════════════════════════════════════╗"
    echo "║  SHARED LIB: Publishing test results     "
    echo "╚══════════════════════════════════════════╝"

    // Create a temporary container from the builder image
    // (we don't run it — we just need to copy files out)
    sh """
        docker create --name ${containerId} ${image}:builder-${buildNumber}
        docker cp ${containerId}:/app/build/test-results.xml test-results.xml
        docker rm ${containerId}
    """

    // Publish to Jenkins dashboard
    // junit is a built-in Jenkins step that parses JUnit XML
    junit 'test-results.xml'

    echo "Test results published to Jenkins dashboard"
}