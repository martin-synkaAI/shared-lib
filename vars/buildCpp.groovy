// ============================================================================
// buildCpp.groovy — Standard C++ Docker build step
// ============================================================================
// Called by product teams as: buildCpp(image: 'mathlib', version: '1.0.0')
//
// This is equivalent to a reusable GitHub Actions workflow.
// Instead of each team writing their own Docker build commands,
// they call this standardized function.
//
// The 'call' method is what Jenkins invokes when a Jenkinsfile says buildCpp()
// 'config' is a Map (like a Python dict) with parameters from the caller.
// ============================================================================

def call(Map config = [:]) {
    // Default values — like Python's def func(image='myapp', version='0.0.0')
    def image   = config.image   ?: 'app'
    def version = config.version ?: '0.0.0'
    def buildNumber = env.BUILD_NUMBER

    echo "╔══════════════════════════════════════════╗"
    echo "║  SHARED LIB: Building ${image} v${version}  "
    echo "╚══════════════════════════════════════════╝"
    echo "Build tag: ${version}-build.${buildNumber}"

    // Run Docker multi-stage build targeting the 'builder' stage
    // This compiles the code, runs tests inside Docker, and runs analysis
    def startTime = System.currentTimeMillis()

    sh """
        docker build \
            --target builder \
            --tag ${image}:builder-${buildNumber} \
            .
    """

    def duration = (System.currentTimeMillis() - startTime) / 1000
    echo "Build completed in ${duration} seconds."
    echo "📊 DORA metric: Build duration = ${duration}s for ${image}"

}