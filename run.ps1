# ============================================================================
# Taxi Park Application Launcher (PowerShell)
# Запуск програми "Таксопарк"
# ============================================================================

Write-Host "Starting application 'Taxi Park'" -ForegroundColor Green
Write-Host ""

# Поточна директорія (повинна бути taxi_park)
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

# Direct test SMTP credentials (hardcoded) - remove after testing
# WARNING: keep credentials out of source in real usage
$env:MAIL_FROM = 'cisinskijroman@gmail.com'
$env:MAIL_PASSWORD = 'auvsdntbpnjivolq'
$env:MAIL_TO = 'cisinskijroman@gmail.com'
$env:MAIL_SMTP_HOST = 'smtp.gmail.com'
$env:MAIL_SMTP_PORT = '587'
# Force artificial startup error for testing (set to '1' or 'true' to enable)
# $env:FORCE_STARTUP_ERROR = '1'

# Перевірка наявності скомпільованого коду
if (-not (Test-Path "target\classes")) {
    Write-Host "Application is not compiled. Compiling..." -ForegroundColor Yellow
    $MAVEN = "C:\Users\Roman\.maven\maven-3.9.15\bin\mvn.cmd"
    & $MAVEN clean compile -q
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Could not compile the code." -ForegroundColor Red
        Write-Host ""
        Write-Host "Try manually:" -ForegroundColor Yellow
        Write-Host "  mvn clean compile" -ForegroundColor Cyan
        Write-Host ""
        exit 1
    }
    Write-Host "Compilation successful." -ForegroundColor Green
    Write-Host ""
}

# Налаштування шляхів
$JAVA = "C:\Users\Roman\.jdk\jdk-25.0.2\bin\java.exe"
$JAVAFX_PATH = "C:\Users\Roman\.m2\repository\org\openjfx"
$LOG4J_PATH = "C:\Users\Roman\.m2\repository\org\apache\logging\log4j"
$M2_REPO = "C:\Users\Roman\.m2\repository"

# Перевірка Java
if (-not (Test-Path $JAVA)) {
    Write-Host "ERROR: JDK 25.0.2 not found." -ForegroundColor Red
    Write-Host "Expected path: $JAVA" -ForegroundColor Yellow
    exit 1
}

# Системні властивості для email
$mailHost = if ($env:MAIL_SMTP_HOST) { $env:MAIL_SMTP_HOST } else { 'smtp.gmail.com' }
$mailPort = if ($env:MAIL_SMTP_PORT) { $env:MAIL_SMTP_PORT } else { '587' }
$mailFrom = if ($env:MAIL_FROM) { $env:MAIL_FROM } else { 'taxypark@example.com' }
$mailPassword = if ($env:MAIL_PASSWORD) { $env:MAIL_PASSWORD } else { 'auvsdntbpnjivolq' }
$mailTo = if ($env:MAIL_TO) { $env:MAIL_TO } else { 'cisinskijroman@gmail.com' }

$javaProps = @(
    "-Dmail.smtp.host=$mailHost"
    "-Dmail.smtp.port=$mailPort"
    "-Dmail.from=$mailFrom"
    "-Dmail.password=$mailPassword"
    "-Dmail.to=$mailTo"
)

if (-not $env:MAIL_FROM -or -not $env:MAIL_PASSWORD -or -not $env:MAIL_TO) {
    Write-Host "WARNING: MAIL_FROM, MAIL_PASSWORD, or MAIL_TO is not set." -ForegroundColor Yellow
    Write-Host "Email notifications will be disabled until these variables are defined." -ForegroundColor Yellow
    Write-Host ""
} else {
    Write-Host "Email notifications enabled." -ForegroundColor Green
    Write-Host "  MAIL_FROM: $env:MAIL_FROM" -ForegroundColor Cyan
    Write-Host "  MAIL_TO:   $env:MAIL_TO" -ForegroundColor Cyan
    Write-Host ""
}

# Список JAR залежностей
$jars = @(
    "target\classes",
    "$JAVAFX_PATH\javafx-base\21.0.2\javafx-base-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-fxml\21.0.2\javafx-fxml-21.0.2-win.jar",
    "$LOG4J_PATH\log4j-core\2.23.1\log4j-core-2.23.1.jar",
    "$LOG4J_PATH\log4j-api\2.23.1\log4j-api-2.23.1.jar",
    "$M2_REPO\org\xerial\sqlite-jdbc\3.45.3.0\sqlite-jdbc-3.45.3.0.jar",
    "$M2_REPO\org\slf4j\slf4j-api\1.7.36\slf4j-api-1.7.36.jar",
    "$M2_REPO\com\sun\mail\javax.mail\1.6.2\javax.mail-1.6.2.jar",
    "$M2_REPO\com\sun\activation\javax.activation\1.2.0\javax.activation-1.2.0.jar"
)

$classpath = $jars -join ";"

# Module Path для JavaFX (необхідний для JPMS)
$modulePath = @(
    "$JAVAFX_PATH\javafx-base\21.0.2\javafx-base-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-fxml\21.0.2\javafx-fxml-21.0.2-win.jar"
) -join ";"

Write-Host "All dependencies configured." -ForegroundColor Green
Write-Host "Directory: $scriptDir" -ForegroundColor Cyan
Write-Host "Database: taxi_park.db" -ForegroundColor Cyan
Write-Host ""
Write-Host "Starting application..." -ForegroundColor Green
Write-Host ""

# Запуск Java програми
& $JAVA `
    --module-path $modulePath `
    --add-modules javafx.controls,javafx.fxml,javafx.graphics `
    -cp $classpath `
    @javaProps `
    ua.lpnu.taxipark.App

# Обробка результату
if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "Application finished successfully." -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "Application finished with error (code: $LASTEXITCODE)" -ForegroundColor Red
}
