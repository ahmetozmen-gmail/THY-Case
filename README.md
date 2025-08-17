# THY Transportation Management System

Transportation management system built with Spring Boot backend and React frontend, designed to make CRUD operations for locations and transportations and finds the routes between to locations.

## 🏗️ Architecture

This project follows **Clean Architecture (Hexagonal Architecture)** principles with clear separation of concerns:

- **Domain Layer**: Core business logic and entities
- **Application Layer**: Application services
- **Infrastructure Layer**: External concerns (database, web, etc.)

### Tech Stack

**Backend:**
- Java 17
- Spring Boot 3.x
- Spring Data JPA
- PostgreSQL
- Maven
- Swagger
- Lombok

**Frontend:**
- React
- Material-UI
- JavaScript
- Vite

**Database:**
- PostgreSQL 15+

## 🚀 Running the Application

To run the application, you need to have Docker installed or have a local PostgreSQL database.

```bash
cd database
docker compose up 
```

If you use docker to create the database, there will be some predefined data in the database. If you run it in your local machine you can use the sql files in the database folder to create the database and insert the data.

## 📦 Backend
To access the backend, you can use the swagger ui.

```bash
http://localhost:8080/swagger-ui.html
```

For the <strong>Postman</strong> collection, you can use the postman collection file in the case folder and import it to your postman.
