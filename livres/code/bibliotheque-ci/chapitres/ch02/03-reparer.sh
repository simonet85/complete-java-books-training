cd atelier/bibliotheque
git revert --no-edit HEAD
git log --oneline
cd ../..
gitlab_local tester | grep -E "Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$|BUILD|PASS|FAIL"
