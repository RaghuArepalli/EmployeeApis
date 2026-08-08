# Employee Management API

A Spring Boot REST API for managing employees and departments. It uses Spring Data JPA and PostgreSQL.

## Requirements

- Java 17 or later
- PostgreSQL

## Configuration

The application runs on port `8083` and connects to the `sampledb` schema of a PostgreSQL database. Configure the datasource in `src/main/resources/application.properties` before starting the app.

For production or shared repositories, keep database credentials out of source control and provide them through environment-specific configuration.

The application uses `spring.jpa.hibernate.ddl-auto=none`, so the `employee` and `department` tables must already exist in the configured schema.

## Run locally

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8083`.

To run tests:

```powershell
.\mvnw.cmd test
```

## API endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/v1/add/department` | Create a department |
| GET | `/api/v1/departments` | List departments |
| GET | `/api/v1/departments/{id}` | Get a department |
| PUT | `/api/v1/update/department/{id}` | Update a department |
| DELETE | `/api/v1/delete/department/{id}` | Delete a department |
| POST | `/api/v1/add/employee` | Create an employee |
| GET | `/api/v1/employees/{id}` | Get an employee |
| PUT | `/api/v1/update/employee/{id}` | Update an employee |
| DELETE | `/api/v1/delete/employee/{id}` | Soft-delete an employee |

## Example requests

Create a department:

```json
{
  "departmentName": "Engineering",
  "location": "Hyderabad"
}
```

Create an employee (replace `departmentId` with an existing department ID):

```json
{
  "firstName": "Ravi",
  "lastName": "Kumar",
  "email": "ravi.kumar@example.com",
  "phone": "9876543210",
  "salary": "65000",
  "hireDate": "2026-08-08",
  "status": true,
  "department": {
    "departmentId": 1
  }
}
```

A Postman collection is included at `src/main/resources/templates/Employee-Management-API.postman_collection.json`.
