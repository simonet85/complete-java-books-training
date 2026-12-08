env -u MSYS_NO_PATHCONV ./mvnw test 2>&1 | grep -E "Tests run:|BUILD (SUCCESS|FAILURE)"
