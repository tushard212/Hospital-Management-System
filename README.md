# Hospital Management System: Backend

A secure, multi-role backend system built with Spring Boot, Java, and PostgreSQL, featuring a layered architecture for managing core hospital operations.

![Language](https://img.shields.io/badge/Language-Java-blue.svg)
![Framework](https://img.shields.io/badge/Framework-Spring%20Boot-green.svg)

## Project Overview

This repository contains the source code for the backend of a multi-role Hospital Management System (HMS). The system is architected using a classic three-layered pattern (Controller → Service → Repository) and is built with the Spring Boot framework to ensure robustness, scalability, and rapid development. [1]

The project is intentionally designed as a Minimum Viable Product (MVP). This strategic approach focuses on delivering a stable foundation with the most critical features first, establishing a solid architectural base that can be extended methodically. The initial scope covers the essential domains of a modern healthcare facility: comprehensive user management, appointment scheduling, secure medical records, and diagnostic reporting workflows. [1] The decision to build an MVP allows for a focused implementation of core functionalities while defining a clear and logical path for future enhancements, such as payment integration and telemedicine capabilities. This demonstrates a product-oriented mindset, prioritizing the delivery of immediate value while planning for long-term growth and complexity.

## Core Features & Scope

The system is designed to serve a diverse set of users within a hospital ecosystem, with a feature set tailored to the specific needs of each role.

### High-Level Feature List

*   **Role-Based Access Control (RBAC):** A robust security model that provides granular permissions for four distinct user types: Patient, Doctor, Lab Technician, and Admin.
*   **Comprehensive User Management:** Secure registration, profile management, and an approval workflow for professional staff.
*   **End-to-End Appointment Scheduling:** A complete workflow for patients to book appointments and for doctors to manage their schedules.
*   **Secure Medical Record & Prescription Management:** Functionality for doctors to create, update, and access patient medical histories and issue prescriptions.
*   **Diagnostic Test Workflow:** A streamlined process for doctors to request diagnostic tests and for lab technicians to process requests and upload results.

### Role-Based Capabilities

The system's functionality is partitioned based on user roles to ensure data privacy and operational efficiency. Each role has a dedicated set of permissions and capabilities.

#### Patient
*   **Account Management:** Register for a new account and manage personal profile information.
*   **Appointment Booking:** Browse doctor availability based on departments and schedule new appointments.
*   **Medical History Access:** View personal medical history, including past diagnoses, prescriptions, and diagnostic reports.
*   **Status Tracking:** Monitor the status of appointments (e.g., Pending, Confirmed, Cancelled).

#### Doctor
*   **Schedule Management:** View a personalized schedule of upcoming patient appointments.
*   **Patient Record Management:** Access and update the medical records of their patients during and after consultations.
*   **Clinical Orders:** Issue new prescriptions and request diagnostic tests from the lab.
*   **Report Viewing:** Track the status of requested tests and view the final diagnostic reports uploaded by technicians.

#### Lab Technician
*   **Secure Registration:** Register for an account, which requires mandatory approval from an administrator to ensure credentials and qualifications are verified.
*   **Test Request Processing:** Receive and manage a queue of incoming diagnostic test requests from doctors.
*   **Report Uploading:** Upload completed diagnostic reports, which are then automatically linked to the corresponding patient's medical record.
*   **Dashboard:** View a dedicated dashboard of pending test requests to manage workload effectively.

#### Admin
*   **User Vetting:** Approve or reject new registration requests from Doctors and Lab Technicians, acting as a gatekeeper for the platform.
*   **Master Data Management:** Manage platform-wide master data, such as the list of hospital departments and available types of diagnostic tests.
*   **System Oversight:** View and manage all users, appointments, and system activity logs for auditing and administrative purposes.

## User Stories

The development of the core features was guided by the following user stories, which capture the primary requirements from the perspective of each user role. [1]

| ID | User Story | Role | Priority |
| :-- | :---------------------------------------------------------------------- | :-------------- | :------- |
| US1 | As a patient, I want to register for an account to book appointments. | Patient | High |
| US2 | As a patient, I want to book an appointment with a doctor. | Patient | High |
| US3 | As a doctor, I want to view my schedule and patient appointments. | Doctor | High |
| US4 | As a doctor, I want to issue a prescription after a consultation. | Doctor | High |
| US5 | As a lab technician, I want to process test requests and upload reports.| Lab Technician | High |
| US6 | As an admin, I want to approve new doctor and labtechnician registrations. | Admin | Medium |

## Technology Stack & Tools

The project leverages a modern, robust, and widely adopted technology stack to ensure performance, security, and maintainability. [1]

*   **Framework:** Spring Boot
*   **Language:** Java
*   **Database:** PostgreSQL
*   **Data Access:** Spring Data JPA / Hibernate
*   **Security:** Spring Security
*   **Build Tool:** Maven
*   **Utilities:** Lombok

## System Architecture and Design Principles

The system's architecture is founded on established software design principles to promote security, maintainability, and separation of concerns.

### Layered Architecture

The application follows a strict three-layered architecture, a proven pattern for building scalable and maintainable enterprise applications.

*   **Controller (API Layer):** This layer is responsible for handling all incoming HTTP requests. Its duties include receiving requests, validating input data (e.g., path variables, request bodies), and delegating the processing to the appropriate service. It acts as the primary interface between the client and the application's business logic.
*   **Service (Business Logic Layer):** This is the core of the application, where all business rules and logic reside. Services orchestrate calls to repositories, perform complex validations, and manage data consistency.
*   **Repository (Data Access Layer):** This layer abstracts all interactions with the PostgreSQL database. By leveraging Spring Data JPA, it provides a clean, high-level interface for performing CRUD (Create, Read, Update, Delete) operations without requiring boilerplate data access code.

### Key Design Choices

Several key design decisions were made to ensure the system is secure, robust, and easy to maintain. [1] These choices reflect a commitment to best practices in modern software development.

*   **Role-Based Security:** The application is secured using Spring Security to enforce strict access control. Endpoints are protected based on user roles, preventing unauthorized access to sensitive data. For example, a patient is programmatically forbidden from accessing another patient's medical records or any doctor-specific endpoints.
*   **Data Transfer Objects (DTOs):** DTOs are used extensively to decouple the API's public contract from the internal database entities. This is a critical design choice for both security and maintainability. By using DTOs, the API exposes only the necessary data fields, preventing sensitive information (like password hashes) from being accidentally leaked. This pattern also allows the internal database model to evolve without breaking the public API contract.
*   **Transactional Services:** Data consistency is paramount in a healthcare system. By applying the `@Transactional` annotation to service methods, the application ensures that a sequence of database operations either completes entirely or fails as a whole, preventing partial updates and maintaining the integrity of the data.
*   **Global Exception Handling:** A centralized exception handling mechanism using `@RestControllerAdvice` is implemented. This allows the application to catch exceptions thrown from any layer and translate them into consistent, well-formatted, and meaningful JSON error responses for the client.
*   **Secure Authentication:** The system prioritizes user security by never storing passwords in plain text. For each user, a unique `PasswordSalt` is generated and combined with the user's password. The result is then hashed to create a secure `PasswordHash`, which is what is stored in the database. This practice makes it computationally infeasible to reverse-engineer passwords even if the database is compromised.

The combination of these design choices creates a system where security and maintainability are not afterthoughts but foundational pillars. The use of DTOs directly supports the goals of Role-Based Access Control by defining *what* data can be exposed, while Spring Security defines *who* can access it. This layered security model is made clean and manageable by the overarching layered architecture, which ensures that security concerns are handled at the appropriate level and not scattered throughout the codebase.

### Core Domain Entities

The domain model is represented by a set of core JPA entities that map to the database schema [1]:
*   **User:** A supertype entity holding common attributes for all users (e.g., username, password hash, name, contact information).
*   **Admins, Doctors, Lab Technicians, Patients:** Subtype entities that extend the `User` entity with role-specific details.
*   **HospitalDepartments & TestTypes:** Master data entities managed by Admins.
*   **Appointments:** Manages the scheduling and status of appointments.
*   **MedicalRecordEntries:** Stores doctors' diagnoses and consultation notes.
*   **Prescriptions:** Stores details of medications prescribed to patients.
*   **TestRequests:** Records diagnostic test requests made by doctors.
*   **DiagnosticReports:** Stores test results uploaded by lab technicians.
*   **ActivityLogs:** Audits significant user actions for traceability.
*   **Notifications:** Manages system-generated alerts for users.

## Project Structure

The project follows a standard package-by-type structure, which promotes modularity and makes the codebase easy to navigate.

system.hospital

├── aspects         // AOP Logging Aspect for cross-cutting concerns
├── config          // SecurityConfig, WebConfig, etc.
├── controller      // REST API Controllers for each domain
├── dto             // Data Transfer Objects for API requests/responses
├── entities        // JPA Entity classes mapping to database tables
├── exceptions      // Custom exception classes and global handler
├── mappers         // conversion of Entities to DTO's and vice versa.
├── repositories    // Spring Data JPA repository interfaces
├── services        // Business logic and transaction management
└── utility         // Utility class for password salt and hash generation

## API Endpoint Documentation

The following tables provide a sample of the key REST API endpoints, organized by functional domain.

### User & Authentication

| HTTP Method | Endpoint Path | Description | Authorized Role(s) |
| :---------- | :------------------------------------------ | :---------------------------------------------- | :----------------- |
| `POST` | `/api/users/register` | Registers a new user (Admin, Doctor, Patient, LabTech), pending for approval in case of doctors and labtech. | Public |
| `GET` | `/api/users/{userId}` | Retrieves a user's details. | Public |
| `GET` | `/api/users` | Retrieves a list of all users. | `Admin` |
| `GET` | `/api/users/patients` | Retrieves a list of Patients. | `Admin` |
| `GET` | `/api/users/doctors` | Retrieves a list of Doctors. | `Admin` |
| `GET` | `/api/users/admins` | Retrieves a list of Admins. | `Admin` |
| `GET` | `/api/users/labtech` | Retrieves a list of Lab Technicians. | `Admin` |
| `GET` | `/api/users/by-username` | Retrieves a user by his username. | `Admin` |
| `GET` | `/api/users/by-email` | Retrieves a user by his email. | `Admin` |
| `PUT` | `/api/users/{userId}/update` | Updates a users's profile. | Public |

### Appointment Domain

| HTTP Method | Endpoint Path | Description | Authorized Role(s) |
| :---------- | :--------------------------------------- | :---------------------------------------------- | :----------------- |
| `POST` | `/api/appointments/book` | Books a new appointment. | `Patient`, `Admin` |
| `GET` | `/api/appointments` | Retrieves list of all appointments. | `Admin` |
| `GET` | `/api/appointments/{appointmentId}` | Retrieves details for a specific appointment. | `Admin` |
| `GET` | `/api/appointments/doctor/{doctorId}` | Retrieves all appointments for the doctor. | `Admin`, `Doctor` |
| `GET` | `/api/appointments/patient/{patientId}` | Retrieves all appointments for the patient. | `Admin`, `Patient` |
| `GET` | `/api/appointments/doctor/{doctorId}/schedule` | Retrieves a doctor's schedule. | `Doctor`, `Admin` |
| `PUT` | `/api/appointments/{id}/update` | Updates appointment status (Confirmed, Rescheduled, Cancelled). | `Doctor`, `Admin` |

### Medical Records & Prescriptions

| HTTP Method | Endpoint Path | Description | Authorized Role(s) |
| :---------- | :--------------------------------------- | :---------------------------------------------- | :----------------- |
| `POST` | `/api/records/add` | Creates a new medical record entry. | `Doctor`, `Admin` |
| `POST` | `/api/prescriptions/add` | Issues a new prescription(s) list. | `Doctor`, `Admin` |
| `GET` | `/api/prescriptions/patient/{patientId}` | Retrieves a patient's prescriptions. | `Patient`, `Admin` |
| `GET` | `/api/prescriptions/{prescriptionId}` | Retrieves a list of prescriptions based on ID. | `Doctor`, `Admin` |
| `GET` | `/api/records/{recordId}` | Retrieves a medical record entry by ID. | `Admin`, `Doctor` |
| `GET` | `/api/records/doctor/{doctorId}` | Retrieves a doctor's medical record entries. | `Admin`, `Doctor` |
| `PUT` | `/api/records/{recordId}/update` | Update a medical record entry. | `Doctor`, `Admin` |
| `PUT` | `/api/prescriptions/{prescriptionId}/update` | Update a list pf Prescriptions. | `Doctor`, `Admin` |

### Diagnostic Tests & Reports

| HTTP Method | Endpoint Path | Description | Authorized Role(s) |
| :---------- | :--------------------------------------- | :---------------------------------------------- | :----------------- |
| `POST` | `/api/test-requests/add` | Creates a new test request. | `Doctor`, `Admin` |
| `GET` | `/api/test-requests` | Retrieves all test requests. | `Admin` |
| `GET` | `/api/test-requests/doctor/{doctorId}` | Retrieves a doctor's test requests. | `Doctor`, `Admin` |
| `PUT` | `/api/test-requests/{testId}/assign` | Assigns a Lab Technician to a Test Request. | `Admin` |
| `PUT` | `/api/test-requests/{testId}/update` | Assigns a Lab Technician to a Test Request. | `Admin`, `Doctor` |
| `POST` | `/api/reports/add` | Generate a patient's diagnostic report. | `Admin`, `Lab Technician` |
| `PUT` | `/api/reports/{reportID}/update` | Update a patient's report. | `Admin`, `Lab Technician` |
| `GET` | `/api/reports/view/{patientId}` | View a patient's report. | `Admin`, `Patient` |
| `GET` | `/api/reports/{reportId}` | Get a diagnostic report. | Public |

## Getting Started: Setup and Installation

Follow these instructions to get the project up and running on your local machine for development and testing purposes.

### Prerequisites

Ensure you have the following software installed on your system:
*   Java Development Kit (JDK) 17 or later
*   Apache Maven 3.6+
*   PostgreSQL 13+
*   An IDE of your choice (e.g., IntelliJ IDEA, Eclipse, VS Code)

### Installation & Configuration

1.  **Clone the repository:**
    ```bash
    git clone [(https://github.com/Khushit-Rathod/Hospital_Management_System)](https://github.com/Khushit-Rathod/Hospital_Management_System.git)
    cd Hospital_Management_System
    ```

2.  **Configure the database:**
    *   Create a new database in your local PostgreSQL instance (e.g., `hospital_db`).
    *   Navigate to the `src/main/resources/` directory and open the `application.properties` file.
    *   Update the following properties to match your local PostgreSQL configuration:
        ```properties
        spring.datasource.url=jdbc:postgresql://localhost:5432/hospital_db
        spring.datasource.username=your_postgres_username
        spring.datasource.password=your_postgres_password
        ```

3.  **Build the project:**
    Use Maven to compile the source code and download all dependencies.
    ```bash
    mvn clean install
    ```

4.  **Run the application:**
    Start the application using the Spring Boot Maven plugin.
    ```bash
    mvn spring-boot:run
    ```

5.  **Access the application:**
    Once the application has started, the API will be available at `http://localhost:8080`.

## Testing Strategy

The project employs a comprehensive, three-tiered testing strategy to ensure code quality, correctness, and reliability. [1]

*   **Unit Tests (JUnit + Mockito):** The service layer, which contains the core business logic, is tested in isolation. JUnit is used as the testing framework, and Mockito is used to create mock objects for dependencies (like repositories). This ensures that the business logic is validated independently of the database or other external systems.
*   **Integration Tests:** These tests verify the interaction between different layers of the application, primarily the service and repository layers. They ensure that data is correctly persisted to and retrieved from the database. These tests typically run against an in-memory database (like H2) or a dedicated test database to avoid interfering with development data.
*   **API Tests:** End-to-end tests are performed on the REST API endpoints to validate the entire request-response cycle. These tests simulate client requests and assert that the application responds with the correct HTTP status codes, headers, and response bodies. This level of testing also validates security rules and data validation logic.

## Project Roadmap: Future Enhancements

The current MVP provides a solid foundation, and the following enhancements are planned as part of the project's strategic roadmap. This roadmap illustrates a clear path from the current state to a more feature-rich, enterprise-grade system.

*   **JWT Authentication:** The first step in scaling the application involves transitioning from the default session-based authentication to a stateless, token-based model using JSON Web Tokens (JWT). This will improve scalability and make it easier to integrate with mobile clients and microservice architectures.
*   **Dockerized Deployment:** To streamline deployment and ensure consistency across environments (local, staging, production), the application will be containerized using Docker. This simplifies the setup process and makes the application more portable.
*   **Dedicated Admin Dashboard:** A full-featured web UI will be developed for the Admin role. This dashboard will provide data visualizations, key performance metrics, and powerful tools for user management and system monitoring, enhancing the operational efficiency of the platform.
*   **Billing & Payments Integration:** To enable commercialization, a payment gateway will be integrated to handle billing for consultations, diagnostic tests, and other hospital services.
*   **Telemedicine Integration:** To meet the growing demand for remote healthcare, a video conferencing solution will be integrated to enable virtual consultations between doctors and patients.
*   **AI-Powered Diagnosis:** The system will be enhanced with machine learning models to assist doctors with preliminary diagnoses. These models will analyze patient symptoms and historical data to provide decision support and improve clinical outcomes.
*   **Advanced Notification System:** The notification system will be upgraded to use a robust message queue like RabbitMQ. This will enable reliable, asynchronous notifications for events like appointment confirmations, test result availability, and prescription updates.

This logical progression of features—from enhancing security and deployment to adding operational and commercial capabilities, and finally integrating advanced clinical technologies—demonstrates a forward-thinking approach to the project's long-term evolution.
