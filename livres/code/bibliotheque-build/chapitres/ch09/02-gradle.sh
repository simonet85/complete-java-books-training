titre "Consommateur Gradle autonome"
cd consommateur-gradle
../gradlew cleanTest test --no-daemon --console=plain 2>&1 | grep -E "Task :|BUILD SUCCESSFUL|BUILD FAILED"
