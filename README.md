```
⠀⠀⠀⠀⠀⠀⠀⠀⠀🚕 Таксопарк — Taxi Park
```

Курсовий проєкт з предмету «Програмування» (Варіант 10).  
Предметна область: **управління автопарком таксі** з ієрархією транспортних засобів.

---

## Функціонал

| # | Вимога | Реалізація |
|---|--------|------------|
| 1 | Ієрархія класів автомобілів | `Vehicle` → `Sedan`, `SUV`, `Minivan`, `ElectricVehicle` |
| 2 | Створити таксопарк | Клас `TaxiFleet`, `FleetService` |
| 3 | Порахувати сумарну вартість | `FleetService.calculateTotalFleetValue()` |
| 4 | Сортування за витратою пального | `VehicleAnalysisService.sortByFuelConsumptionAsc/Desc()` |
| 5 | Пошук за діапазоном швидкостей | `VehicleAnalysisService.findBySpeedRange()` |

**Додатково:**
- Графічний інтерфейс на JavaFX (темно-синя/бурштинова тема)
- Збереження даних у SQLite через JDBC
- Аналітика: кругова та стовпчаста діаграми, KPI-картки
- Логування через Log4j2 з ротацією файлів
- Email-сповіщення про критичні помилки (javax.mail)

---

## Технологічний стек

- **Java 21** + **JPMS** (named module `ua.lpnu.taxipark`)
- **JavaFX 21.0.2** — GUI
- **SQLite JDBC 3.45.3** — персистентність
- **Log4j2 2.23.1** — логування
- **JUnit 5 + Mockito** — тестування (ціль ≥ 90 % JaCoCo)
- **Maven** — збірка

---

## Швидкий старт

### Вимоги

- JDK 21+
- Maven 3.8+

### Запуск

**Windows (PowerShell):**
```powershell
.\run.ps1
```

**Windows (CMD):**
```bat
run.bat
```

**Або напряму:**
```bash
mvn javafx:run
```

### Збірка та тести

```bash
# Запустити всі тести
mvn test

# Побудувати fat-JAR (без JavaFX, потрібен JRE з JavaFX)
mvn package -DskipTests

# Звіт покриття JaCoCo
mvn verify
# → target/site/jacoco/index.html
```

---

## Структура проєкту

```
taxi_park/
├── pom.xml
├── run.bat
├── run.ps1
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── module-info.java
│   │   │   └── ua/lpnu/taxipark/
│   │   │       ├── App.java                       # точка входу JavaFX
│   │   │       ├── model/
│   │   │       │   ├── Vehicle.java               # абстрактний базовий клас
│   │   │       │   ├── Sedan.java
│   │   │       │   ├── SUV.java
│   │   │       │   ├── Minivan.java
│   │   │       │   ├── ElectricVehicle.java
│   │   │       │   ├── TaxiFleet.java
│   │   │       │   └── VehicleStatus.java
│   │   │       ├── dao/
│   │   │       │   ├── VehicleRepository.java     # інтерфейс
│   │   │       │   ├── FleetSettingsRepository.java
│   │   │       │   ├── DatabaseManager.java       # Singleton + схема БД
│   │   │       │   ├── JdbcVehicleRepository.java
│   │   │       │   └── JdbcFleetSettingsRepository.java
│   │   │       ├── service/
│   │   │       │   ├── FleetService.java
│   │   │       │   └── VehicleAnalysisService.java
│   │   │       ├── ui/
│   │   │       │   ├── MainWindow.java
│   │   │       │   ├── VehicleDialog.java
│   │   │       │   ├── StatusChangeDialog.java
│   │   │       │   ├── SearchDialog.java
│   │   │       │   ├── AnalyticsDialog.java
│   │   │       │   └── FleetSettingsDialog.java
│   │   │       └── util/
│   │   │           └── SmtpEmailNotifier.java
│   │   └── resources/
│   │       ├── log4j2.xml
│   │       └── styles.css
│   └── test/
│       └── java/ua/lpnu/taxipark/
│           ├── model/
│           │   ├── VehicleTest.java
│           │   └── TaxiFleetTest.java
│           ├── dao/
│           │   ├── JdbcVehicleRepositoryTest.java
│           │   └── JdbcFleetSettingsRepositoryTest.java
│           └── service/
│               ├── FleetServiceTest.java
│               └── VehicleAnalysisServiceTest.java
├── logs/
└── taxi_park.db                                   # створюється автоматично
```

---

## Архітектурні рішення

Проєкт навмисно відрізняється від аналогічних лабораторних робіт:

| Аспект | Цей проєкт | Типова лабораторна |
|--------|------------|--------------------|
| UI | JavaFX (графічний) | Консоль |
| Персистентність | SQLite / JDBC | Файл / ArrayList |
| Ієрархія | 4 підтипи | Плоский клас |
| Логування | Log4j2 | System.out |
| Тести | JUnit 5 + Mockito | Немає |
| Модульна система | JPMS (`module-info`) | Немає |

---

## Автор

Студент групи _____, ЛПНУ, 2025
