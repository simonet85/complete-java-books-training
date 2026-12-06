(cd bibliotheque && ./mvnw -q spring-boot:run 2>&1) | grep -E "skipping startup|Failed to configure|Reason:"
