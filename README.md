# Library System

A client–server library management application built with **JavaFX**, **MySQL**, and the **OCSF** networking framework. The system supports two user roles—**members (subscribers)** and **librarians**—and covers everyday library operations such as borrowing, returning, reserving books, and generating reports.

Developed as **Assignment 3** for *Software Engineering Methods* (Group 20).

## Features

### Members (Subscribers)
- Log in with username and password
- Search and view available books
- Borrow, return, and reserve books
- View personal borrowing history
- Receive notifications

### Librarians
- Log in with librarian credentials
- Manage subscribers (view, add, update)
- Process book returns and extend loan periods
- View and manage the book catalog
- Send and clear notifications
- Generate **loan reports** and **subscriber reports**

### Server
- JavaFX GUI for starting/stopping the server
- Handles multiple concurrent client connections
- Persists all data in a MySQL database

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| UI | JavaFX (FXML + CSS) |
| Networking | OCSF (Object Client–Server Framework) |
| Database | MySQL 8 |
| Serialization | Jackson (JSON) |
| IDE | IntelliJ IDEA |

## Project Structure

```
LibrarySystem/
├── Client/                 # JavaFX client application
│   └── Client/src/
│       ├── client/         # Connection, controllers, models, reports
│       └── gui/            # FXML layouts and CSS stylesheets
├── Server/                 # JavaFX server application
│   └── Server/src/
│       ├── dao/            # Data access objects
│       ├── models/         # Domain models
│       ├── server/         # Server logic and client handler
│       └── gui/            # Server UI
├── G20_Assignment3_DB.sql  # MySQL schema and sample data
├── Client.jar              # Pre-built client executable
└── Server.jar              # Pre-built server executable
```

## Prerequisites

- **JDK 17** or later (with JavaFX support)
- **MySQL 8** running locally
- MySQL Connector/J (included via IntelliJ library configuration when building from source)

## Database Setup

1. Start MySQL on your machine.
2. Import the database schema and sample data:

   ```bash
   mysql -u root -p < G20_Assignment3_DB.sql
   ```

   This creates a database named `Library` with tables for books, subscribers, librarians, borrowing history, reservations, and notifications.

3. Update the database credentials in `Server/Server/src/server/DBConnection.java` if your MySQL username or password differs from the defaults:

   ```java
   private static final String USER = "root";
   private static final String PASSWORD = "your_password";
   ```

## Running the Application

### Option 1: Pre-built JARs (quickest)

1. Make sure MySQL is running and the `Library` database is imported.
2. Start the server:

   ```bash
   java -jar Server.jar
   ```

3. In the server window, enter a port (default **5555**) and click **Start**.
4. Start the client:

   ```bash
   java -jar Client.jar
   ```

5. In the client connection screen, enter `localhost` and the server port, then log in.

### Option 2: Run from IntelliJ IDEA

1. Open the `Server` and `Client` folders as IntelliJ projects.
2. Ensure JDK 17 and the configured libraries (MySQL Connector, Jackson, OCSF) are available.
3. Run `Server.java` (main class: `Server`) and start listening on a port.
4. Run `Client.java` (main class: `client.Client`) and connect to the server.

## Sample Login Credentials

These accounts are included in `G20_Assignment3_DB.sql`:

| Role | Username | Password |
|------|----------|----------|
| Librarian | `lib1` | `123` |
| Librarian | `lib2` | `123` |
| Member | `sub1` | `123` |
| Member | `sub2` | `123` |
| Member | `mike` | `123` |

## Architecture

```
┌─────────────┐         TCP (OCSF)          ┌─────────────┐
│   Client    │ ◄──────────────────────────► │   Server    │
│  (JavaFX)   │      JSON messages           │  (JavaFX)   │
└─────────────┘                              └──────┬──────┘
                                                    │
                                                    ▼
                                             ┌─────────────┐
                                             │   MySQL     │
                                             │  (Library)  │
                                             └─────────────┘
```

The client sends typed command strings (e.g. `LOGIN_MEMBER`, `BORROW_BOOK`, `GENERATE_LOAN_REPORT`) to the server. The server's `ClientHandler` routes each request to the appropriate DAO, and responses are serialized as JSON back to the client.

## Author

**Mike Obeid** — [GitHub](https://github.com/mikeobeid)

## License

This project was created for academic purposes.
