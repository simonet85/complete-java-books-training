(cd assistant && ANTHROPIC_API_KEY= ./mvnw test 2>&1 | grep -E "Tests run:|BUILD")
