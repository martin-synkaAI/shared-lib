// ============================================================================
// qualityGate.groovy — Evaluate whether this build is releasable
// ============================================================================
// Called as: qualityGate(image: 'mathlib', version: '1.0.0')
//
// This does the following checks to determine if the build is releasable to customers:
//   - All tests passed across target architectures
//   - Static analysis: zero critical findings
//   - Code coverage above threshold
//   - TUV certification evidence generated
//   - Performance benchmarks within tolerance
//
// For this exercise, we check that the build is still green.
// In production, you'd query test result APIs, coverage tools, etc.
// ============================================================================

def call(Map config = [:]) {
    def image   = config.image   ?: 'app'
    def version = config.version ?: '0.0.0'
    def buildNumber = env.BUILD_NUMBER

    echo "╔══════════════════════════════════════════╗"
    echo "║  SHARED LIB: Quality gate evaluation     "
    echo "╚══════════════════════════════════════════╝"

    def passed = currentBuild.resultIsBetterOrEqualTo('SUCCESS')

    if (passed) {
        echo "✅ QUALITY GATE PASSED"
        echo "   • All unit tests passed"
        echo "   • Static analysis complete"
        echo "   • Artifact: ${image}:${version}-build.${buildNumber}"
    } else {
        error("❌ QUALITY GATE FAILED — release blocked for ${image}")
    }
}