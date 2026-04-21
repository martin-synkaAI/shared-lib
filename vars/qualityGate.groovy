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
    echo "║  SHARED LIB: Quality gate (Python)    "
    echo "╚══════════════════════════════════════════╝"

    // Install Python deps and run the gate evaluator
    sh """
        pip3 install --quiet requests jinja2 GitPython 2>/dev/null || true
        python3 scripts/evaluate_gates.py \
            --test-results test-results.xml \
            --analysis-report cppcheck-report.xml \
            --version ${version}
    """

    def passed = currentBuild.resultIsBetterOrEqualTo('SUCCESS')

    echo "Quality gate evaluation complete"
}