#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "Taxi Park launcher for macOS (mirrors Windows run.ps1)"

test -x "$(command -v mvn)" || {
  echo "ERROR: Maven is not installed or not in PATH." >&2
  echo "Install Maven and run again." >&2
  exit 1
}

# Direct test SMTP credentials (hardcoded) - remove after testing
# WARNING: keep credentials out of source in real usage
export MAIL_FROM='cisinskijroman@gmail.com'
export MAIL_PASSWORD='auvsdntbpnjivolq'
export MAIL_TO='cisinskijroman@gmail.com'
export MAIL_SMTP_HOST='smtp.gmail.com'
export MAIL_SMTP_PORT='587'
# Force artificial startup error for testing (set to '1' or 'true' to enable)
# export FORCE_STARTUP_ERROR='1'

if [[ -z "${MAIL_FROM:-}" || -z "${MAIL_PASSWORD:-}" || -z "${MAIL_TO:-}" ]]; then
  echo "WARNING: MAIL_FROM, MAIL_PASSWORD, or MAIL_TO is not set."
  echo "Email notifications will be disabled until these variables are defined."
  echo ""
else
  echo "Email notifications enabled."
  echo "  MAIL_FROM: ${MAIL_FROM}"
  echo "  MAIL_TO:   ${MAIL_TO}"
  echo ""
fi

echo "Compiling Taxi Park..."
mvn clean compile -q

# locate java
JAVA="$(command -v java || echo java)"

# local m2 repo
M2_REPO="${HOME}/.m2/repository"
JAVAFX_PATH="$M2_REPO/org/openjfx"
LOG4J_PATH="$M2_REPO/org/apache/logging/log4j"

# helper to find javafx jars (mac classifier if present)
find_javafx_jar(){
  module=$1
  # try mac classifier first, then any
  jar=$(find "$JAVAFX_PATH/$module" -maxdepth 2 -type f -name "${module}-*-mac*.jar" -print -quit || true)
  if [[ -z "$jar" ]]; then
    jar=$(find "$JAVAFX_PATH/$module" -maxdepth 2 -type f -name "${module}-*-*.jar" -print -quit || true)
  fi
  echo "$jar"
}

javafx_base=$(find_javafx_jar javafx-base)
javafx_controls=$(find_javafx_jar javafx-controls)
javafx_graphics=$(find_javafx_jar javafx-graphics)
javafx_fxml=$(find_javafx_jar javafx-fxml)

if [[ -z "$javafx_base" || -z "$javafx_controls" || -z "$javafx_graphics" || -z "$javafx_fxml" ]]; then
  echo "ERROR: Could not find JavaFX jars in local m2 repository: $JAVAFX_PATH" >&2
  exit 1
fi

# build classpath
CLASSPATH_ITEMS=("target/classes" "$javafx_base" "$javafx_controls" "$javafx_graphics" "$javafx_fxml")
CLASSPATH_ITEMS+=("$LOG4J_PATH/log4j-core/2.23.1/log4j-core-2.23.1.jar" "$LOG4J_PATH/log4j-api/2.23.1/log4j-api-2.23.1.jar")
CLASSPATH_ITEMS+=("$M2_REPO/org/xerial/sqlite-jdbc/3.45.3.0/sqlite-jdbc-3.45.3.0.jar")
CLASSPATH_ITEMS+=("$M2_REPO/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar")
CLASSPATH_ITEMS+=("$M2_REPO/com/sun/mail/javax.mail/1.6.2/javax.mail-1.6.2.jar")
CLASSPATH_ITEMS+=("$M2_REPO/com/sun/activation/javax.activation/1.2.0/javax.activation-1.2.0.jar")

classpath=$(IFS=:; echo "${CLASSPATH_ITEMS[*]}")

modulepath=$(IFS=:; echo "$javafx_base:$javafx_controls:$javafx_graphics:$javafx_fxml")

echo "Running Taxi Park..."

"$JAVA" \
  --module-path "$modulepath" \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics \
  -cp "$classpath" \
  -Dmail.smtp.host="${MAIL_SMTP_HOST:-smtp.gmail.com}" \
  -Dmail.smtp.port="${MAIL_SMTP_PORT:-587}" \
  -Dmail.from="${MAIL_FROM:-taxypark@example.com}" \
  -Dmail.password="${MAIL_PASSWORD:-auvsdntbpnjivolq}" \
  -Dmail.to="${MAIL_TO:-cisinskijroman@gmail.com}" \
  ua.lpnu.taxipark.App

