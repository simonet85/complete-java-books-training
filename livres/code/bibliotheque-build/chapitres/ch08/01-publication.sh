titre "Publication Gradle dans build/repo-gradle"
rm -rf build/repo-gradle
gw publish

titre "POM publiés"
find build/repo-gradle -name "*.pom" | sed 's#build/repo-gradle/##' | sort
