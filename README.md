# HomeNest – House Rental Platform

HomeNest is a web-based house rental platform developed using Java and Spring Boot. It connects property owners and tenants, making property listing and rental management easier.

## Technologies Used

- Java
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- MySQL
- REST API
- HTML
- CSS
- JavaScript

## Features

- User Registration and Login
- Role-Based Access (Admin, Owner, Tenant)
- Property Listing and Management
- Property Search
- Rental Request Management
- House Visit Scheduling
- Notifications
- Reviews and Ratings
- Admin Dashboard

## Project Architecture

The application follows a layered architecture:

- **Controller Layer:** Handles incoming HTTP requests and REST API endpoints.
- **Service Layer:** Contains business logic and application operations.
- **Repository Layer:** Handles database operations using Spring Data JPA.
- **Entity Layer:** Represents database tables and their relationships.

## Security

- JWT-based authentication.
- Spring Security for API protection.
- Role-based authorization for Admin, Owner, and Tenant.

## Database

MySQL is used to store application data, including:

- Users
- Properties
- Rental Requests
- House Visits
- Notifications
- Reviews

## How to Run the Project

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Configure MySQL database credentials in `application.properties`.
4. Create the database.
5. Run the Spring Boot application.
6. Open the application in your browser.

## Future Improvements

- Online Payment Integration
- Email Notifications
- Advanced Property Search

## Author

Developed as a Java Full Stack Development project.