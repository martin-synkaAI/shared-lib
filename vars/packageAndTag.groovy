// ============================================================================
// packageAndTag.groovy — Build runtime image, extract package, tag release
// ============================================================================
// Called as: packageAndTag(image: 'mathlib', version: '1.0.0')
//
// This combines packaging + conditional tagging in one step.
// The runtime image (tiny, no build tools) is what ships.
// Tagging only happens on main or release branches.
// ============================================================================

def call(Map config = [:]) {
    def image   = config.image   ?: 'app'
    def version = config.version ?: '0.0.0'
    def buildNumber = env.BUILD_NUMBER
    def buildTag = "${version}-build.${buildNumber}"

    echo "╔══════════════════════════════════════════╗"
    echo "║  SHARED LIB: Package and tag             "
    echo "╚══════════════════════════════════════════╝"

    // Build the slim runtime image
    sh "docker build --target runtime --tag ${image}:${buildTag} ."

    // Extract the distributable package (tar.gz)
    def pkgContainer = "pkg-${image}-${buildNumber}"
    sh """
        docker create --name ${pkgContainer} ${image}:builder-${buildNumber}
        docker cp ${pkgContainer}:/app/build/*.tar.gz ${image}-${buildTag}.tar.gz || true
        docker rm ${pkgContainer}
    """

    archiveArtifacts artifacts: "${image}-*.tar.gz", allowEmptyArchive: true

    // Tag release — only on main or release branches
    def branch = env.BRANCH_NAME ?: env.GIT_BRANCH ?: 'unknown'
    if (branch == 'main' || branch.startsWith('release/') || 
        branch == 'origin/main' || branch.contains('main')) {
        sh """
            docker tag ${image}:${buildTag} ${image}:${version}
            docker tag ${image}:${buildTag} ${image}:latest
        """
        echo "🏷️  Tagged: ${image}:${version} and ${image}:latest"
    } else {
        echo "⏭️  Skipped tagging (branch: ${branch}, not main/release)"
    }
}