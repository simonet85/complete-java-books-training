jenkins_cli build bibliotheque -s -v \
  | grep -E "^\[Pipeline\] \{ \(|^\+ |Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$|Recording|Archiving|sha256|construite|Finished|Completed"
