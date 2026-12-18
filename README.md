# Theater Seat Availability

A web application developed using Kotlin and Spring Boot.
The application allows users to check the availability, price
and description of seats in a theater.

The theater consists of 540 seats distributed across 15 rows
(A–O), with 36 seats per row.

The application also supports database initialization and
persistence using Spring Data JPA, Hibernate and H2 Database.

## Technologies and versions

| Technology | Version |
|---|---|
| Java (JDK) | 21 |
| Kotlin | 2.2.21 |
| Spring Boot | 4.0.10 |
| Maven | 3.10.2 |
| H2 Database | 2.4.240 |
| Hibernate ORM | 7.2.25.Final |

Additional technologies used in the project include:

- Spring Web MVC
- Spring Data JPA
- Thymeleaf
- Spring Boot DevTools
- JUnit 5

## Prerequisites

Before running the application, make sure you have:

- Java Development Kit (JDK) 21 installed.
- An internet connection for downloading dependencies.
- A web browser.
- Port 8080 available.

The project includes Maven Wrapper, so a separate Maven
installation is optional.

H2 Database is embedded in the application and requires
no separate installation.

## Running the application

### 1. Download the project

Clone the repository or download and extract the ZIP file.

### 2. Open the project

Open a terminal in the project's root directory,
where the `pom.xml` file is located.

### 3. Verify Java installation

```bash
java -version
```

### 4. Build the project

Windows (PowerShell):

```powershell
.\mvnw.cmd clean install
```

macOS/Linux:

```bash
sh mvnw clean install
```

Wait until Maven displays `BUILD SUCCESS`.

### 5. Start the application

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
sh mvnw spring-boot:run
```

### 6. Open the application

Once the application has started, open the following
URL in your browser:

http://localhost:8080/

The Theater Booking page should appear.

## Running with IntelliJ IDEA

Alternatively, the application can be started using
IntelliJ IDEA.

1. Open IntelliJ IDEA.
2. Select File → Open.
3. Select the project's root directory.
4. Import the project as a Maven project.
5. Set the Project SDK to Java 21.
6. Wait for Maven to download all dependencies.
7. Open `TheaterApplication.kt`.
8. Run the `main()` function.
9. Open http://localhost:8080/ in your browser.

## Database configuration

The application uses a file-based H2 database.

The database configuration is located in:

`src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:h2:file:./theater
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

The database is stored locally in `theater.mv.db`
and persists between application restarts.

## Initializing the database

If the database is empty, navigate to:

http://localhost:8080/bootstrap

This endpoint performs the following operations:

1. Retrieves all 540 seats from TheaterService.
2. Saves them using SeatRepository.saveAll().
3. Returns the booking page.

**Important:** The database included in the ZIP file
already contains 540 seats. Running bootstrap again
after restarting the application may create duplicate
records.

## Testing the application

### Test seat availability

1. Navigate to http://localhost:8080/.
2. Select a seat number.
3. Select a row.
4. Click **Check availability**.
5. Verify that the result is displayed below the form.

### Manual test cases

| Row | Seat | Expected result |
|---|---|---|
| A | 1 | Restricted View, $16.50, available |
| A | 5 | Best View, $21, available |
| C | 10 | Standard Seat, $18, available |
| N | 10 | Cheaper Seat, $14.50, available |
| O | 36 | Back Row, $14.50, available |
| A | 37 | Seat not found |
| P | 1 | Seat not found |
| Q | 37 | Seat not found |

The dropdown menus include invalid seat numbers and
rows to allow testing of error handling.

The application should display "Seat not found"
without crashing.

### Current limitations

BookingService currently returns true for all existing
seats. Seat availability is simulated and actual
reservations are not implemented.

Seat lookups are currently performed using the
in-memory seat collection in TheaterService.

## Testing database persistence

### 1. Open the H2 Console

Navigate to:

http://localhost:8080/h2-console/

### 2. Connect to the database

| Setting | Value |
|---|---|
| Driver Class | org.h2.Driver |
| JDBC URL | jdbc:h2:file:./theater |
| User Name | sa |
| Password | Leave empty |

Click **Connect**.

### 3. Retrieve all seats

```sql
SELECT * FROM seats;
```

### 4. Verify the total number of seats

```sql
SELECT COUNT(*) FROM seats;
```

Expected result: 540 seats after initialization.

### 5. Retrieve all seats in a specific row

```sql
SELECT * FROM seats
WHERE seat_row = 'A';
```

Expected result: 36 seats.

### 6. Verify persistence

1. Stop the application.
2. Restart the application.
3. Reconnect to the H2 Console.
4. Execute the following query again:

```sql
SELECT COUNT(*) FROM seats;
```

The previously stored seats should still exist.

## Running automated tests

Stop the running application before executing the tests
to release the database file.

Windows (PowerShell):

```powershell
.\mvnw.cmd test
```

macOS/Linux:

```bash
sh mvnw test
```

The included contextLoads() test verifies that the
Spring application context starts successfully.

A successful test run should display `BUILD SUCCESS`.

## Available endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Displays the booking page |
| POST | `/checkAvailability` | Checks seat availability |
| GET | `/bootstrap` | Initializes the database |
| GET | `/h2-console/` | Opens the H2 Console |

## Project structure

```text
src/main/
├── kotlin/se/yrgo/theater/
│   ├── control/
│   │   ├── MainController.kt
│   │   └── CheckAvailabilityBackingBean.kt
│   ├── data/
│   │   └── SeatRepository.kt
│   ├── domain/
│   │   └── Seat.kt
│   ├── service/
│   │   ├── BookingService.kt
│   │   └── TheaterService.kt
│   └── TheaterApplication.kt
└── resources/
    ├── templates/
    │   ├── seatBooking.html
    │   └── helloworld.html
    └── application.properties
```

## Stopping the application

Press `Ctrl+C` in the terminal or click the Stop button
in IntelliJ IDEA.