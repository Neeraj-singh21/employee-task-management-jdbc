<!-- Author: Neeraj Singh -->
# run.sh

Linux / macOS / Git Bash counterpart to `run.bat`. Run `chmod +x run.sh && ./run.sh`.

`set -e` ensures the script stops right away if `database.properties` is missing or Maven fails, rather than trying to launch an outdated JAR.
