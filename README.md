# LogiTech - Logistics Management System

LogiTech is a full-stack logistics management web application designed to streamline supply chain operations. It features real-time tracking visualization, fleet management, shipment processing, and role-based access control.

## Project Overview

The application allows logistics companies to manage:

* **Shipments:** Create, track, and update delivery statuses.
* **Fleet:** Manage vehicles (Trucks, Vans, Drones) and their availability.
* **Customers:** Maintain a database of clients.
* **Locations:** Manage geographical points for route mapping.
* **Users:** Role-based internal user management (Admin, Manager, Staff, Driver).

The system includes an interactive dashboard with analytics and a map visualization powered by Leaflet.

## Technology Stack

### Backend
* **Language:** Java 21
* **Framework:** Spring Boot 3.5.7
* **Database:** H2 Database (In-Memory)
* **Persistence:** Spring Data JPA (Hibernate)
* **Security:** Custom Session Management & SHA-256 Password Hashing
* **Build Tool:** Gradle / Maven

### Frontend
* **Framework:** React 18
* **Styling:** Tailwind CSS v3
* **Routing:** React Router DOM v6
* **Maps:** Leaflet & React-Leaflet
* **Charts:** Recharts
* **Icons:** Lucide React
* **Notifications:** React Hot Toast

## Features

### Dashboard & Analytics
* Real-time metrics (Total Shipments, Active Fleet, Completion Rate).
* Interactive Map showing active routes (Polyline between Origin and Destination).
* Charts for Cargo Types and Shipment Status distribution.

### Shipment Management
* Create new shipments with dropdown selection for Customers and Locations.
* Assign vehicles to specific shipments.
* Update status (Pending -> In Transit -> Delivered/Cancelled).
* **Automatic Fleet Status Update:** When a shipment becomes "In Transit", the assigned vehicle becomes "On Route". When "Delivered", the vehicle becomes "Available".
* **Print Delivery Order:** Generate a printable HTML Surat Jalan.

### Fleet Management
* Add, Edit, and Delete vehicles.
* Track fuel levels and current location.
* Status indicators (Available, On Route, Maintenance).

### Master Data Management
* **Customers:** CRM for managing client contact details.
* **Locations:** Manage cities and coordinates (Latitude/Longitude) used for the map system.
* **Users:** Admin-only module to manage internal staff and assign roles.

### Authentication & Security
* Login system with session persistence (localStorage).
* Role-Based Access Control (RBAC) restricting menu access based on user roles.
* Password hashing for secure storage.

## Prerequisites

* **Java Development Kit (JDK):** Version 17 or 21.
* **Node.js:** Version 18 or higher.
* **npm:** Included with Node.js.

## Installation & Setup

### 1. Backend Setup (Spring Boot)

1.  Open the project folder in IntelliJ IDEA.
2.  Wait for Gradle/Maven to resolve dependencies.
3.  Locate the main class: `src/main/java/com/logistic/logistic/logistic/LogisticApplication.java`.
4.  Run the application.

The server will start on `http://localhost:8080`.

> **Note:** The application uses an H2 In-Memory database. Every time you restart the backend, the database resets to the initial state defined in the CommandLineRunner seeder.

### 2. Frontend Setup (React)

1.  Open a terminal and navigate to the frontend directory (e.g., `logistic-frontend`).
2.  Install dependencies:
    ```bash
    npm install
    ```
3.  If you haven't installed the map and chart libraries yet, run:
    ```bash
    npm install leaflet react-leaflet recharts react-router-dom lucide-react react-hot-toast
    ```
4.  Start the development server:
    ```bash
    npm start
    ```

The application will open at `http://localhost:3000`.

## Default Credentials

The system seeds a default administrator account on startup:

| Key | Value |
| :--- | :--- |
| **Username** | `admin` |
| **Password** | `admin123` |
| **Role** | `ADMIN` |

## Database Console

You can access the raw database to verify data:

* **URL:** `http://localhost:8080/h2-console`
* **JDBC URL:** `jdbc:h2:mem:logisticdb`
* **Username:** `sa`
* **Password:** *(Leave blank)*

## Project Structure

```text
project-root/
├── src/main/java/.../      # Java Spring Boot Backend
│   ├── config/             # CORS Configuration
│   ├── controller/         # REST API Controllers
│   ├── model/              # JPA Entities
│   ├── repository/         # Data Access Layer
│   └── service/            # Business Logic
└── logistic-frontend/      # React Frontend
    ├── public/
    └── src/
        ├── components/     # UI Components (Views, Sidebar)
        ├── App.js          # Main Routing & Logic
        └── index.js        # Entry Point
```
## API Endpoints

* `GET/POST` **`/api/shipments`** - Manage shipments
* `GET/POST` **`/api/fleet`** - Manage vehicles
* `GET/POST` **`/api/customers`** - Manage customers
* `GET/POST` **`/api/users`** - Manage users
* `GET/POST` **`/api/locations`** - Manage map locations
* `POST` **`/api/auth/login`** - User authentication
