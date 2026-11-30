# GeForce - Online Project Management Tool

[![Java CI with Maven](https://github.com/D-gaurai/Online-project-Management-Tool/actions/workflows/maven.yml/badge.svg)](https://github.com/D-gaurai/Online-project-Management-Tool/actions/workflows/maven.yml)
[![Tests Passing](https://img.shields.io/badge/Tests-21%20Passed-brightgreen)](https://github.com/D-gaurai/Online-project-Management-Tool)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-brightgreen)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17%2B-blue)](https://adoptium.net/)

A full-stack project built with Spring Boot (backend), HTML5/CSS3/Vanilla JavaScript (Progressive Web App frontend), and MySQL 8. Designed following enterprise-grade object-oriented architecture, interface-based abstraction, strongly typed domain exception handling, and resource leak prevention.

---

## 1. What You Need To Install (do this first)

| Tool | What it's for | Link |
|---|---|---|
| **JDK 17** (Java Development Kit) | Runs the Spring Boot backend | https://adoptium.net/ (choose version 17, LTS) |
| **Apache Maven** | Builds the backend project, downloads dependencies | https://maven.apache.org/download.cgi |
| **MySQL Server** | The database | https://dev.mysql.com/downloads/installer/ |
| **MySQL Workbench** | GUI to view/manage your database | Comes bundled with MySQL Installer above |
| **VS Code** | Code editor | https://code.visualstudio.com/ |
| **Postman** | For testing backend APIs directly | https://www.postman.com/downloads/ |
| **Git** | Version control, for GitHub | https://git-scm.com/downloads |

### VS Code Extensions to install (open VS Code → Extensions tab → search and install):
- **Extension Pack for Java** (by Microsoft) — lets VS Code understand and run Java/Maven projects
- **Spring Boot Extension Pack** (by VMware/Pivotal) — adds a "Run" button for Spring Boot apps
- **Live Server** (by Ritwick Dey) — lets you open the frontend HTML files with a real local server (needed so `fetch()` calls work properly)

### How to check installs worked (open a terminal and run):
```
java -version      → should show version 17.x
mvn -version        → should show Maven version + point to Java 17
mysql --version      → should show a MySQL version
```

---

## 2. Folder Structure

```
ProjectManagement/
├── .github/
│   └── workflows/
│       └── maven.yml          → Automated CI/CD pipeline (Maven test & build)
├── backend/                   → Spring Boot Java project
│   ├── src/
│   │   ├── main/java/...      → REST Controllers, Services (Interfaces & Impl), Repositories, Entities
│   │   ├── main/resources/... → application.properties, static frontend assets
│   │   └── test/java/...      → Automated JUnit 5 & Mockito test suites (21 unit tests)
│   ├── pom.xml
│   └── .gitignore
├── frontend/                  → Progressive Web App (HTML/CSS/JS)
│   ├── index.html, login.html, register.html, dashboard.html,
│   │   projects.html, project-details.html, tasks.html, profile.html
│   ├── css/style.css
│   └── js/ (api.js, common.js, auth.js, dashboard.js, projects.js,
│             project-details.js, tasks.js, profile.js)
├── database/
│   └── schema.sql             → reference schema
└── README.md                  → documentation
```

---

## 3. Database Setup (do this before running the backend)

1. Open **MySQL Workbench**, connect to your local MySQL server.
2. Run this single command:
   ```sql
   CREATE DATABASE project_management;
   ```
3. When the backend starts for the first time, Hibernate will automatically create all tables (`users`, `projects`, `project_members`, `tasks`, `comments`, `notifications`) inside `project_management`.

---

## 4. Open the Project in VS Code

1. Open VS Code → **File → Open Folder** → select the `ProjectManagement` folder.
2. Wait a few seconds for Java extension to index `backend/pom.xml`.

---

## 5. Set Environment Variables

Before running, set these in your terminal:

**Windows (PowerShell):**
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="thisIsALongRandomSecretKeyAtLeast32CharactersLong"
```

**Mac/Linux (bash/zsh):**
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=thisIsALongRandomSecretKeyAtLeast32CharactersLong
```

---

## 6. Run the Backend

```bash
cd backend
mvn spring-boot:run
```

**Expected result:** `Tomcat started on port(s): 8080`.

---

## 7. Run the Frontend

1. In VS Code, right-click `frontend/login.html`.
2. Click **"Open with Live Server"**.
3. Access at `http://127.0.0.1:5500/frontend/login.html` or `http://localhost:8080/login.html`.

---

## 8. Test It End-to-End

1. Register account with role `MANAGER`.
2. Create project from Dashboard → Projects → New Project.
3. Add tasks, assign deadlines and priorities, post comments, update task status.
4. Export project tasks directly to CSV using the streaming endpoint.

---

## 9. Common Errors & Fixes

| Error | Cause | Fix |
|---|---|---|
| `Access denied for user 'root'` | Wrong DB_PASSWORD | Re-check the environment variable in Step 5 |
| `Unknown database 'project_management'` | Forgot Step 3 | Run `CREATE DATABASE project_management;` |
| Port 8080 already in use | Previous process running | Stop existing process or terminate port 8080 |

---

## 10. Progressive Web App (PWA)
This project is configured as an installable PWA with service worker caching and web app manifest. Users can install it directly to their desktop or mobile browser.

---

## 11. Architecture & Design Patterns

```mermaid
flowchart TD
    Client["Client / PWA UI (Fetch API)"] --> Filter["JwtAuthFilter (Stateless Bearer Token)"]
    Filter --> Controller["REST Controllers (ProjectController, TaskController)"]
    
    subgraph ServiceLayer["Service Abstraction Layer (DIP & ISP)"]
        Interface["Service Interfaces (ProjectService, TaskService, DataExportService)"]
        Impl["Concrete Implementations (ProjectServiceImpl, TaskServiceImpl, DataExportServiceImpl)"]
        Interface -.-> Impl
    end
    
    Controller --> Interface
    Impl --> Repository["Spring Data JPA Repositories"]
    Repository --> DB[("MySQL 8 Database")]
    
    subgraph ExceptionHandling["Centralized Exception Management"]
        DomainEx["DomainException Hierarchy (404, 403, 409, 400)"]
        Advice["GlobalExceptionHandler (@RestControllerAdvice)"]
        DomainEx -.-> Advice
        Advice --> ErrorResp["Standardized ApiError JSON"]
    end
    
    Impl -.-> DomainEx
```

### 1. Interface-Based Abstraction & SOLID Principles
1. **Generic Service Contracts (`service/base/`):**
   - `ReadOnlyService<T, ID>`: Standard immutable query operations (`getById`, `getAll`).
   - `EntityService<RES, REQ, ID>`: Extends `ReadOnlyService` and defines full CRUD contracts (`create`, `update`, `delete`).
2. **Domain Service Contracts (`service/`):**
   - `ProjectService`, `TaskService`, `UserService`, `AuthService`, `CommentService`, `DashboardService`, `NotificationService`, `DataExportService`, `DeadlineReminderService`, `CurrentUserProvider`.
3. **Dependency Inversion (SOLID DIP):**
   - Controllers and services inject interfaces rather than concrete implementations via constructor injection. This guarantees loose coupling and allows replacing implementations with Mockito mocks during unit testing.

### 2. Domain-Specific Exception Hierarchy
```mermaid
flowchart LR
    DomainException["DomainException (Base Abstract)"]
    DomainException --> DomainNotFound["DomainNotFoundException (404)"]
    DomainException --> DomainAccessDenied["DomainAccessDeniedException (403)"]
    DomainException --> DuplicateResource["DuplicateResourceException (409)"]
    DomainException --> DomainValidation["DomainValidationException (400)"]

    DomainNotFound --> PNF["ProjectNotFoundException"]
    DomainNotFound --> TNF["TaskNotFoundException"]
    DomainNotFound --> UNF["UserNotFoundException"]
    
    DomainAccessDenied --> PAD["ProjectAccessDeniedException"]
    DomainAccessDenied --> TAD["TaskAccessDeniedException"]
    
    DuplicateResource --> DPM["DuplicateProjectMemberException"]
    DuplicateResource --> UAE["UserAlreadyExistsException"]
    
    DomainValidation --> ITS["InvalidTaskStatusException"]
    DomainValidation --> ITP["InvalidTaskPriorityException"]
```
* **No Generic `catch (Exception e)`:** Specific domain exceptions convey exact business failure semantics and HTTP status codes.
* **Global Interception (`GlobalExceptionHandler`):** Translates all domain exceptions into structured `ApiError` responses containing timestamps, status codes, error codes, and messages.

### 3. Resource Safety & Stream/Database Operations (`try-with-resources`)
```mermaid
sequenceDiagram
    participant Controller
    participant DataExportService
    participant TaskRepository
    participant DB as MySQL Cursor
    participant Client

    Controller->>DataExportService: exportProjectTasksToCsv(projectId, outputStream)
    activate DataExportService
    Note over DataExportService: try-with-resources block opened
    DataExportService->>TaskRepository: streamAllByProjectId(projectId)
    TaskRepository->>DB: Open JDBC Cursor (HINT_FETCH_SIZE=50)
    loop Stream rows
        DB-->>DataExportService: Task entity
        DataExportService->>Client: Flush formatted CSV line
    end
    Note over DataExportService: AutoCloseable guarantees closure
    DataExportService-->>TaskRepository: Close Stream<Task>
    TaskRepository-->>DB: Close JDBC ResultSet & Statement
    deactivate DataExportService
```
* **Memory & Connection Leak Prevention:** All database cursors, character streams (`OutputStreamWriter`, `BufferedWriter`), and JDBC connections are wrapped in `try-with-resources` blocks to ensure immediate closure upon exit.

---

## 12. Automated Testing & Verification (JUnit 5 + Mockito)

The project includes unit test coverage across service interfaces, domain exceptions, and streaming operations:

| Test Suite | Class Tested | Key Behaviors Verified | Status |
|---|---|---|---|
| **ProjectServiceTest** | `ProjectServiceImpl` | Project creation, Member access denial (403), ProjectNotFound (404), Duplicate member check (409) | ✅ Passed (6/6) |
| **TaskServiceTest** | `TaskServiceImpl` | Task creation, Member creation restriction, Status update permissions, InvalidTaskStatus (400) | ✅ Passed (7/7) |
| **DataExportServiceTest** | `DataExportServiceImpl` | Safe CSV streaming via try-with-resources, ProjectNotFound validation, Safe JDBC statement closure | ✅ Passed (3/3) |
| **GlobalExceptionHandlerTest** | `GlobalExceptionHandler` | Mapping of DomainNotFound (404), AccessDenied (403), Conflict (409), and Validation (400) to ApiError | ✅ Passed (5/5) |
| **Total** | | **21 Automated Tests** | **✅ 100% Passed** |

Run tests locally using Maven:
```bash
cd backend
mvn clean test
```
