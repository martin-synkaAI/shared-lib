// ============================================================================
// cppPipeline.groovy — THE FULL PIPELINE IN ONE CALL
// ============================================================================
// This is the top-level function that product teams call.
// It orchestrates all the other shared library functions.
//
// Product team Jenkinsfile becomes just:
//
//   @Library('shared-lib') _
//   cppPipeline(image: 'mathlib', version: '1.0.0')
//
// That's it. Three lines. Everything standardized.
//
// GitHub Actions equivalent:
//   uses: org/platform/.github/workflows/cpp-service.yml@v3
//   with:
//     image: mathlib
//     version: '1.0.0'
// ============================================================================

def call(Map config = [:]) {
    def image   = config.image   ?: 'app'
    def version = config.version ?: '0.0.0'

    pipeline {
        agent any

        options {
            timeout(time: 30, unit: 'MINUTES')
            buildDiscarder(logRotator(numToKeepStr: '10'))
            timestamps()
        }

        stages {
            stage('Checkout') {
                steps {
                    checkout scm
                    echo "Building ${image} v${version}"
                }
            }
            stage('Build') {
                steps {
                    // Calls vars/buildCpp.groovy
                    buildCpp(image: image, version: version)
                }
            }
            stage('Test Results') {
                steps {
                    runTests(image: image)
                }
            }
            stage('Static Analysis') {
                steps {
                    staticAnalysis(image: image)
                }
            }
            stage('Quality Gate') {
                steps {
                    qualityGate(image: image, version: version)
                }
            }
            stage('Package & Tag') {
                steps {
                    packageAndTag(image: image, version: version)
                }
            }
        }

        post {
            always {
                echo "Cleaning up..."
                sh "docker image rm ${image}:builder-${env.BUILD_NUMBER} || true"
            }
            success { echo "✅ Pipeline SUCCEEDED for ${image} v${version}" }
            failure { echo "❌ Pipeline FAILED for ${image}" }
        }
    }
}