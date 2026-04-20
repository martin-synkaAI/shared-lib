# Shared Pipeline Library

Standardized CI/CD pipeline functions for all product teams.

## Usage

In your Jenkinsfile:

```groovy
@Library('iar-shared-lib') _
cppPipeline(image: 'your-product', version: '1.0.0')
```

## Available functions

| Function | Description |
|---|---|
| `cppPipeline()` | Full pipeline: build → test → analyze → gate → package |
| `buildCpp()` | Docker multi-stage build for C++ projects |
| `runTests()` | Extract and publish JUnit test results |
| `staticAnalysis()` | Extract and archive cppcheck reports |
| `qualityGate()` | Evaluate release readiness |
| `packageAndTag()` | Build runtime image, extract package, tag release |

## Owned by

Release Engineering team