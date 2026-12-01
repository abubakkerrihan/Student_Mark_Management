# Student Mark Management System

Spring Boot REST API + MySQL + HTML/Bootstrap/JavaScript.

## 1. Install (once)
1. JDK 17 or 21 - https://adoptium.net
2. IntelliJ IDEA (free Community use is fine; it includes Maven) - https://www.jetbrains.com/idea/download
3. MySQL Server and MySQL Workbench - https://dev.mysql.com/downloads/
   Remember the root password you set during installation.

## 2. Run
1. Unzip the file.
2. IntelliJ: File > Open > select the `student-mark-system` folder (the one with `pom.xml`).
   Click "Load Maven Project" / "Trust" if asked. Wait for downloads to finish (needs internet).
3. Open `src/main/resources/application.properties` and set `spring.datasource.password`
   to YOUR MySQL password.
4. Make sure MySQL is running. The database and table are created automatically.
   (To create them by hand, run `database/schema.sql` in Workbench.)
5. Open `StudentMarkApplication.java` and click the green Run button.
6. Wait for `Started StudentMarkApplication` in the console.
7. Open http://localhost:8080
8. Optional demo data: run `database/sample-data.sql` once in Workbench, then refresh the page.

Command line alternative (if Maven is installed): `mvn spring-boot:run`

### Backup: run without MySQL
IntelliJ: Run > Edit Configurations > Active profiles: `h2`
(if that box is hidden, add the environment variable `SPRING_PROFILES_ACTIVE=h2`).
Command line: `mvn spring-boot:run "-Dspring-boot.run.profiles=h2"`
Data is lost when the app stops.

### Tests
IntelliJ: right-click `src/test/java` > Run All Tests. Or `mvn test`. They use H2.

## 3. API

| Operation | Method and path | Success |
|---|---|---|
| Add | POST /api/v1/marks | 201 |
| List all | GET /api/v1/marks | 200 |
| Get one | GET /api/v1/marks/{studentId} | 200 |
| Update | PUT /api/v1/marks/{studentId} | 200 |
| Delete | DELETE /api/v1/marks/{studentId} | 204 |
| Threshold report | GET /api/v1/marks/reports/threshold?minMarks=60 | 200 |
| Subject report | GET /api/v1/marks/reports/subject?subject=Science | 200 |
| Top scorers | GET /api/v1/marks/reports/top?limit=3 | 200 |

Errors: 400 for invalid input, 404 for an unknown ID.

Postman body for POST and PUT (header Content-Type: application/json):

    {
      "studentName": "Aarav Sharma",
      "subject": "Mathematics",
      "marks": 92,
      "examDate": "2026-11-10"
    }

## 4. Common problems

| Message | Fix |
|---|---|
| Access denied for user 'root' | Wrong password in application.properties |
| Communications link failure | Start the MySQL service |
| Port 8080 already in use | Set server.port=8081 and open that port |
| Cannot resolve symbol / red code | Right-click pom.xml > Maven > Reload Project |
| release version not supported | File > Project Structure > SDK: choose JDK 17 or 21 |

## 5. Viva notes

**Flow:** Browser > Controller > Service > Repository > MySQL.

- **Entity** (`StudentMark`): maps one Java object to one table row.
- **DTO** (`StudentMarkDTO`): data exchanged with the client, so the table class is not exposed.
- **Repository**: extending `JpaRepository` gives save, findAll, findById and delete.
- **Derived queries**: Spring builds SQL from names such as `findByMarksGreaterThanEqual`.
- **Why @Query on the top-scorer method?** Without a number, "Top" in a method name means Top 1.
  The explicit query lets `PageRequest.of(0, limit)` control the count.
- **Pageable**: page 0, size = limit, so the first N rows sorted by marks. Ties are ordered by ID,
  and exactly N rows are returned even if the next student has the same marks.
- **Validation**: annotations on the DTO (`@Valid`) and checks again in the service.
- **GlobalExceptionHandler**: converts exceptions to 400 / 404 JSON responses.
- Each row is one exam mark; `StudentID` is the auto-generated record ID, as in the specification.
- The Pass / Distinction limits (40 and 75) are a display choice in `app.js`.
