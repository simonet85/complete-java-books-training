./mvnw -B test 2>&1 | grep -E "Tests run: [0-9]+, Failures|BUILD" | tail -n 2
