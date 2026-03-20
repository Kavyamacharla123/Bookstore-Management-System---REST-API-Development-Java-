# Bookstore Management System REST API

A fully functional set of RESTful APIs for managing a bookstore. It includes features for book management, user authentication (with JWT), and order processing. Built using Java, Spring Boot, Spring Security, Data JPA, and MySQL.

## Features

*   **User Authentication & Authorization**: Registered customers and admins with JWT-based secure access. Role-based endpoint protection with Spring Security.
*   **Book Management**: Admins can add, update, and delete books. Anyone can view books with pagination and search functionality.
*   **Order Management**: Customers can place orders for books. Admins can view all orders and update statuses.
*   **Pagination & Searching**: Easy handling of large numbers of books and orders.
*   **Error Handling**: Global exception handling with meaningful JSON error responses.

## Tech Stack

*   **Java 17**
*   **Spring Boot 3.2.3**
*   **Spring Security & JWT**: For authentication and role-based access control.
*   **Spring Data JPA**: For database operations.
*   **MySQL**: Relational database.
*   **Lombok**: Reduces boilerplate code.
*   **Swagger / OpenAPI (Springdoc)**: For automatic API documentation.

## Running Locally

### Prerequisites

*   Java 17 installed
*   Maven installed
*   MySQL Server installed and running

### Setup

1.  Create a MySQL database named `bookstore_db` (or it will be created automatically if `createDatabaseIfNotExist=true` is set).
    *   Setup root password in `src/main/resources/application.properties` (Currently configured `root` / `root`).
2.  Run the application using Maven:
    ```bash
    mvn spring-boot:run
    ```

## API Documentation (Swagger)

Once the application is running, you can view the complete API documentation and test the endpoints directly using Swagger UI:

**http://localhost:8080/swagger-ui/index.html**

## Key API Endpoints

### Authentication
*   `POST /api/register`: Register a customer (Returns JWT).
*   `POST /api/auth/register-admin`: Register an admin (Returns JWT).
*   `POST /api/login`: Login (Returns JWT).

### Books (Public access for GET, Admin for others)
*   `GET /api/books`: Get all books (supports `page`, `size`, `search` query parameters).
*   `GET /api/books/{id}`: Get book details.
*   `POST /api/books`: Add a new book (Admin only).
*   `PUT /api/books/{id}`: Update a book (Admin only).
*   `DELETE /api/books/{id}`: Delete a book (Admin only).

### Orders
*   `POST /api/orders`: Place a new order (Customer only, requires Bearer Token).
*   `GET /api/orders/myorders`: View your past orders (Customer only).
*   `GET /api/orders/{id}`: View specific order details.
*   `GET /api/orders`: View all orders (Admin only).
*   `PUT /api/orders/{id}/status`: Update order status (Admin only).

## Testing
Run unit tests with Maven:
```bash
mvn test
```
