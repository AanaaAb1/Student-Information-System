# Student Information System (SIS)

## A Professional Distributed Application Using Java RMI

---

## 📋 Table of Contents

1. [Project Overview](#project-overview)
2. [What is RMI?](#what-is-rmi)
3. [How RMI Works in This Project](#how-rmi-works-in-this-project)
4. [Architecture](#architecture)
5. [Data Flow & Transmission](#data-flow--transmission)
6. [Project Structure](#project-structure)
7. [Features](#features)
8. [Requirements](#requirements)
9. [Installation & Setup](#installation--setup)
10. [Running the Application](#running-the-application)
11. [Code Logic Explanation](#code-logic-explanation)
12. [API Reference](#api-reference)
13. [Database Schema](#database-schema)
14. [Troubleshooting](#troubleshooting)

---

## 🎓 Project Overview

The **Student Information System (SIS)** is a distributed enterprise application built using **Java Remote Method Invocation (RMI)** technology. This system allows multiple clients to connect to a central server to perform CRUD (Create, Read, Update, Delete) operations on student records stored in a PostgreSQL database.

### Key Technologies:
- **Java RMI** - For distributed communication between client and server
- **PostgreSQL** - For persistent data storage
- **Java Swing** - For graphical user interface
- **Maven** - For project build and dependency management
- **JDBC** - For database connectivity

---

## 🔍 What is RMI?

**Java Remote Method Invocation (RMI)** is a Java API that allows an object running in one Java Virtual Machine (JVM) to invoke methods on an object running in a different JVM. RMI enables distributed computing by making remote method calls as simple as local method calls.

### RMI Key Concepts:

1. **Remote Interface**: An interface that defines methods which can be called remotely
2. **Remote Object**: An implementation of a remote interface that can be accessed from other JVMs
3. **Stub**: A client-side proxy that represents the remote object
4. **Skeleton**: A server-side proxy that dispatches calls to the actual implementation
5. **RMI Registry**: A naming service that holds references to remote objects
6. **Serialization**: Objects must be Serializable to be transmitted over the network

### RMI Communication Flow:

```
┌─────────────┐                    ┌─────────────┐
│   CLIENT    │                    │   SERVER    │
│    (JVM 1)  │                    │    (JVM 2)  │
└──────┬──────┘                    └──────┬──────┘
       │                                  │
       │   1. Lookup Registry             │
       │ ────────────────────────────────►│
       │                                  │
       │   2. Return Remote Stub          │
       │◄─────────────────────────────── │
       │                                  │
       │   3. Call Remote Method          │
       │ ────────────────────────────────►│
       │         (Serialized Data)        │
       │                                  │
       │   4. Execute & Return Result     │
       │◄─────────────────────────────── │
       │        (Serialized Result)       │
       │                                  │
       ▼                                  ▼
```

---

## 🔧 How RMI Works in This Project

### 1. **Remote Interface Definition** (`StudentService.java`)

The remote interface defines the contract for all remote operations:

```java
public interface StudentService extends Remote {
    String SERVICE_NAME = "StudentService";
    
    Student addStudent(Student student) throws RemoteException, ...;
    Student getStudent(int studentId) throws RemoteException, ...;
    List<Student> getAllStudents() throws RemoteException, ...;
    // ... more methods
}
```

**Key Points:**
- Extends `java.rmi.Remote` interface
- All methods declare `throws RemoteException`
- Located in `shared` package (accessible by both client and server)

### 2. **Remote Implementation** (`StudentServiceImpl.java`)

The server-side implementation of the remote interface:

```java
public class StudentServiceImpl extends UnicastRemoteObject 
        implements StudentService {
    
    public StudentServiceImpl() throws RemoteException {
        super();  // Exports the object for remote access
    }
    
    @Override
    public Student addStudent(Student student) throws RemoteException {
        // Implementation logic here
        return Database.addStudent(student);
    }
}
```

**Key Points:**
- Extends `UnicastRemoteObject` (automatic export)
- Implements the remote interface
- Handles business logic and database operations

### 3. **Server Startup** (`ServerMain.java`)

```java
public class ServerMain {
    public static void main(String[] args) {
        // 1. Create RMI Registry on port 1099
        Registry registry = LocateRegistry.createRegistry(1099);
        
        // 2. Create the service implementation
        StudentServiceImpl service = new StudentServiceImpl();
        
        // 3. Bind the service to the registry
        registry.rebind("StudentService", service);
    }
}
```

### 4. **Client Connection** (`ClientMain.java`)

```java
public class ClientMain {
    public static void main(String[] args) {
        // 1. Get the RMI registry
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        
        // 2. Lookup the remote service (gets a stub)
        StudentService service = (StudentService) registry.lookup("StudentService");
        
        // 3. Use the service (calls are automatically serialized)
        Student student = service.getStudent(1);
    }
}
```

---

## 🏗️ Architecture

### Three-Tier Architecture:

```
┌─────────────────────────────────────────────────────────────────┐
│                      PRESENTATION TIER                           │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                    Client Application                      │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐   │  │
│  │  │  LoginFrame │  │  MainFrame  │  │   ClientUI      │   │  │
│  │  └─────────────┘  └─────────────┘  └─────────────────┘   │  │
│  └───────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │ RMI Remote Calls
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                       BUSINESS TIER                              │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                   StudentServiceImpl                       │  │
│  │  ┌─────────────────────────────────────────────────────┐  │  │
│  │  │ • Validation    • Exception Handling   • Logging   │  │  │
│  │  └─────────────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │ JDBC Calls
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                        DATA TIER                                 │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                     PostgreSQL Database                    │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐   │  │
│  │  │   Students  │  │    Users    │  │   Indexes       │   │  │
│  │  │   Table     │  │    Table    │  │                 │   │  │
│  │  └─────────────┘  └─────────────┘  └─────────────────┘   │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### Component Diagram:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              CLIENT                                      │
│                                                                          │
│   ┌───────────────┐     ┌───────────────┐     ┌───────────────┐        │
│   │  LoginFrame   │────►│  ClientMain   │────►│   ClientUI    │        │
│   │  (GUI)        │     │  (Entry)      │     │  (Dashboard)  │        │
│   └───────┬───────┘     └───────────────┘     └───────────────┘        │
│           │                                                               │
│           │ Uses                                                         │
│           ▼                                                               │
│   ┌───────────────────────────────────────────┐                          │
│   │    ClientMain.getStudentService()         │                          │
│   │    (Returns RMI Stub)                     │                          │
│   └───────────────────────────────────────────┘                          │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
                                    │ RMI Network Call
                                    │ (Java Serialization)
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                              SERVER                                      │
│                                                                          │
│   ┌───────────────────────────────────────────────────────────────┐      │
│   │                      RMI Registry                              │      │
│   │                   (Port 1099)                                  │      │
│   └───────────────────────────────────────────────────────────────┘      │
│                                   │                                     │
│              ┌────────────────────┼────────────────────┐                 │
│              │                    │                    │                 │
│              ▼                    ▼                    ▼                 │
│   ┌──────────────────┐ ┌──────────────────┐ ┌──────────────────┐         │
│   │  ServerMain      │ │StudentServiceImpl│ │   Database       │         │
│   │  (Entry Point)   │ │  (Remote Impl)   │ │   (JDBC)         │         │
│   │  • Create Registry│ │  • CRUD Ops     │ │  • Connection   │         │
│   │  • Bind Service  │ │  • Validation   │ │  • SQL Queries  │         │
│   └──────────────────┘ └──────────────────┘ └──────────────────┘         │
│                                                                          │
└──────────────────────────────────────────────────────────────────────────┘
                                    │
                                    │ JDBC
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                           DATABASE (PostgreSQL)                          │
│                                                                          │
│   ┌─────────────────────┐  ┌─────────────────────┐                       │
│   │      students       │  │       users         │                       │
│   │   ┌───────────┐     │  │   ┌───────────┐    │                       │
│   │   │id (PK)    │     │  │   │id (PK)    │    │                       │
│   │   │name       │     │  │   │username   │    │                       │
│   │   │email (UN) │     │  │   │password   │    │                       │
│   │   │course     │     │  │   │role       │    │                       │
│   │   │phone      │     │  │   │student_id │    │                       │
│   │   │address    │     │  │   └───────────┘    │                       │
│   │   └───────────┘     │  └─────────────────────┘                       │
│   └─────────────────────┘                                               │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## 📊 Data Flow & Transmission

### 1. Client-to-Server Communication (Add Student):

```
Step 1: Client creates Student object
        ┌─────────────────────────────┐
        │ Student:                    │
        │   id: 0 (auto-generated)    │
        │   name: "John Doe"          │
        │   email: "john@email.com"   │
        │   course: "Computer Science"│
        │   phone: "123-456-7890"     │
        │   address: "123 Main St"    │
        └─────────────────────────────┘

Step 2: Serialization (Object → Byte Stream)
        ┌────────────────────────────────────────────┐
        │  [STUDENT_CLASS][id][name][email][course] │
        │  [phone][address][timestamps]              │
        └────────────────────────────────────────────┘
                          │
                          ▼ (Network)
        
Step 3: Server receives and deserializes
        ┌────────────────────────────────────────────┐
        │  Student student = (Student) in.readObject │
        └────────────────────────────────────────────┘

Step 4: Server processes
        ┌────────────────────────────────────────────┐
        │  1. Validate student data                  │
        │  2. Check if email exists                  │
        │  3. Insert into database                   │
        │  4. Get generated ID                       │
        │  5. Return Student with ID                │
        └────────────────────────────────────────────┘

Step 5: Response serialization (Student → Byte Stream)
        ┌────────────────────────────────────────────┐
        │  [STUDENT_CLASS][id][name][email][course] │
        │  [phone][address][created_at][updated_at] │
        └────────────────────────────────────────────┘
                          │
                          ▼ (Network)
        
Step 6: Client receives deserialized Student
        ┌────────────────────────────────────────────┐
        │  Student newStudent = service.addStudent() │
        │  newStudent.getId() // Returns generated ID│
        └────────────────────────────────────────────┘
```

### 2. Remote Method Invocation Sequence:

```
┌─────────────────────────────────────────────────────────────────────┐
│                          TIMELINE                                    │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  CLIENT                              SERVER                         │
│    │                                    │                            │
│    │ 1. Client calls:                   │                            │
│    │    service.addStudent(student)     │                            │
│    │───────────────────────────────────►│                            │
│    │                                    │                            │
│    │ 2. Local JVM marshals arguments    │                            │
│    │    (Java Serialization)            │                            │
│    │    ────────────────────────────────│                            │
│    │                                    │                            │
│    │                                    │ 3. Server receives         │
│    │                                    │    deserializes arguments  │
│    │                                    │                            │
│    │                                    │ 4. Stub calls skeleton     │
│    │                                    │    dispatchRemoteCall()    │
│    │                                    │                            │
│    │                                    │ 5. skeleton calls          │
│    │                                    │    StudentServiceImpl      │
│    │                                    │    .addStudent()           │
│    │                                    │                            │
│    │                                    │ 6. Business Logic:         │
│    │                                    │    - Validate              │
│    │                                    │    - Database.addStudent() │
│    │                                    │                            │
│    │                                    │ 7. Server JVM marshals     │
│    │                                    │    return value            │
│    │◄───────────────────────────────────│                            │
│    │    (Serialized Student object)     │                            │
│    │                                    │                            │
│    │ 8. Client JVM unmarshals result    │                            │
│    │    into local Student object       │                            │
│    │                                    │                            │
│    ▼                                    ▼                            │
└─────────────────────────────────────────────────────────────────────┘
```

### 3. Object Serialization Process:

```
┌─────────────────────────────────────────────────────────────────────┐
│                      SERIALIZATION PROCESS                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│   Student Object                      Byte Stream                    │
│   ┌─────────────────────┐           ┌──────────────────────────┐    │
│   │ @Serializable       │           │ 0xAC ED (Magic Number)   │    │
│   │ ────────────────────│ ────────► │ 0x00 05 (Version)        │    │
│   │ int id              │           │                          │    │
│   │ String name         │           │ [id=4 bytes]             │    │
│   │ String email        │           │ [name UTF-8 length]      │    │
│   │ String course       │           │ [name UTF-8 bytes]       │    │
│   │ String phone        │           │ [email UTF-8 length]     │    │
│   │ String address      │           │ [email UTF-8 bytes]      │    │
│   │ LocalDateTime created│          │ [course UTF-8 length]    │    │
│   │ LocalDateTime updated│          │ [course UTF-8 bytes]     │    │
│   └─────────────────────┘           │ [phone UTF-8 length]     │    │
│                                     │ [phone UTF-8 bytes]      │    │
│                                     │ ... more fields ...      │    │
│                                     └──────────────────────────┘    │
│                                                                      │
│   Process:                                                            │
│   1. Write magic number (0xACED)                                      │
│   2. Write version (0x0005)                                           │
│   3. Write class descriptor                                           │
│   4. Write field values in order                                      │
│   5. Write END block (0x78)                                           │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
StudentInformationSystem/
├── pom.xml                                    # Maven configuration
├── README.md                                  # This documentation
├── config/
│   └── db.properties                          # Database & RMI config
├── lib/
│   └── postgresql-42.7.1.jar                 # PostgreSQL JDBC driver
├── src/main/
│   ├── java/com/sis/
│   │   ├── shared/                           # Shared classes
│   │   │   ├── Student.java                  # Student model (Serializable)
│   │   │   ├── StudentService.java           # Remote interface
│   │   │   └── Exceptions.java               # Custom exceptions
│   │   ├── server/                           # Server-side classes
│   │   │   ├── ServerMain.java               # Server entry point
│   │   │   ├── StudentServiceImpl.java       # Remote implementation
│   │   │   └── Database.java                 # JDBC operations
│   │   ├── client/                           # Client-side classes
│   │   │   ├── ClientMain.java               # Client entry point
│   │   │   ├── ClientUI.java                 # Swing GUI
│   │   │   └── LoginFrame.java               # Login screen
│   │   └── utils/                            # Utility classes
│   │       ├── ConfigReader.java             # Config file reader
│   │       ├── Validation.java               # Input validation
│   │       └── SISLogger.java                # Logging utility
│   └── resources/
│       └── database/
│           └── schema.sql                    # Database schema
├── logs/                                      # Application logs
│   ├── sis.log                               # Server logs
│   └── client.log                            # Client logs
└── target/
    └── classes/                              # Compiled Java classes
```

---

## ✨ Features

### Core Features:
- ✅ **Add Students** - Register new students with full details
- ✅ **View Students** - List all students or view individual records
- ✅ **Update Students** - Modify existing student information
- ✅ **Delete Students** - Remove student records
- ✅ **Search** - Find students by name or course
- ✅ **Authentication** - Role-based login (Admin/Student)
- ✅ **Statistics** - View student counts and course distribution

### Technical Features:
- 🔄 **RMI Distributed Computing** - Client-server architecture
- 🗄️ **PostgreSQL Integration** - Reliable data persistence
- 🛡️ **Input Validation** - Comprehensive data validation
- 📊 **Connection Pooling** - Efficient database connections
- 📝 **Comprehensive Logging** - Track all operations
- 🎨 **Professional GUI** - User-friendly Swing interface
- ⚠️ **Error Handling** - Graceful exception management

---

## 📦 Requirements

### Software Requirements:
- **Java Development Kit (JDK) 8 or higher**
- **Apache Maven 3.6+**
- **PostgreSQL 12 or higher**
- **Git** (optional, for version control)

### Verify Installation:
```bash
# Check Java version
java -version

# Check Maven version
mvn -version

# Check PostgreSQL
psql --version
```

---

## 🛠️ Installation & Setup

### Step 1: Install PostgreSQL

**On Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
```

**On macOS (using Homebrew):**
```bash
brew install postgresql
brew services start postgresql
```

**On Windows:**
Download from https://www.postgresql.org/download/windows/

### Step 2: Create Database and User

```bash
# Login to PostgreSQL
sudo -u postgres psql

# Create database
CREATE DATABASE student_information_system;

# Create user
CREATE USER sis_user WITH PASSWORD 'your_password';

# Grant privileges
GRANT ALL PRIVILEGES ON DATABASE student_information_system TO sis_user;

# Exit
\q
```

### Step 3: Configure Database Settings

Edit `config/db.properties`:
```properties
db.url=jdbc:postgresql://localhost:5432/student_information_system
db.username=sis_user
db.password=your_password
rmi.host=localhost
rmi.port=1099
```

### Step 4: Build the Project

```bash
cd StudentInformationSystem
mvn clean package
```

### Step 5: Initialize Database Schema

```bash
# Run the schema script
psql -U sis_user -d student_information_system -f src/main/resources/database/schema.sql
```

Or use the automated setup script:
```bash
chmod +x setup-database.sh
./setup-database.sh
```

---

## 🚀 Running the Application

### Option 1: Using Shell Scripts (Recommended)

**Start the Server:**
```bash
chmod +x run-server.sh
./run-server.sh
```

**Start the Client:**
```bash
chmod +x run-client.sh
./run-client.sh
```

**CLI Client:**
```bash
chmod +x run-client-cli.sh
./run-client-cli.sh
```

### Option 2: Using Maven

**Start the Server:**
```bash
mvn exec:java -Dexec.mainClass="com.sis.server.ServerMain"
```

**Start the Client:**
```bash
mvn exec:java -Dexec.mainClass="com.sis.client.ClientMain"
```

### Option 3: Using Java Command

**Compile first:**
```bash
mvn clean compile
```

**Start Server:**
```bash
java -cp "target/classes:lib/*" com.sis.server.ServerMain
```

**Start Client:**
```bash
java -cp "target/classes:lib/*" com.sis.client.ClientMain
```

---

## 💻 Code Logic Explanation

### 1. Server Startup Sequence

```java
// ServerMain.java - main() method flow:

public static void main(String[] args) {
    // 1. Load Configuration
    //    - Reads config/db.properties
    //    - Sets up DB URL, username, password
    ConfigReader.initialize("config/db.properties");
    
    // 2. Initialize Database Connection
    //    - Creates connection pool (10 connections)
    //    - Tests connection
    Database.initialize();
    
    // 3. Initialize Schema
    //    - Creates students table if not exists
    //    - Creates users table if not exists
    //    - Creates indexes
    Database.initializeSchema();
    
    // 4. Create RMI Registry
    //    - Starts registry on port 1099
    //    - Or connects to existing registry
    registry = LocateRegistry.createRegistry(1099);
    
    // 5. Create and Export Remote Object
    //    - Creates StudentServiceImpl instance
    //    - UnicastRemoteObject.exportObject() makes it remote
    studentServiceImpl = new StudentServiceImpl();
    
    // 6. Bind Service to Registry
    //    - Makes service available for lookup
    //    - Service name: "StudentService"
    registry.rebind(SERVICE_NAME, studentServiceImpl);
    
    // 7. Server Ready
    //    - Logs startup information
    //    - Waits for client connections
}
```

### 2. Client Connection Sequence

```java
// ClientMain.java - main() method flow:

public static void main(String[] args) {
    // 1. Load Configuration
    //    - Reads RMI host and port
    ConfigReader.initialize("config/db.properties");
    RMI_HOST = ConfigReader.getRmiHost();
    RMI_PORT = ConfigReader.getRmiPort();
    
    // 2. Get RMI Registry
    //    - Connects to registry at RMI_HOST:RMI_PORT
    //    - Returns Registry stub
    Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
    
    // 3. Lookup Remote Service
    //    - Requests "StudentService" from registry
    //    - Returns StudentService stub
    //    - Stub handles all serialization/deserialization
    studentService = (StudentService) registry.lookup(SERVICE_NAME);
    
    // 4. Start UI
    //    - Creates and shows LoginFrame
    //    - User can now make RMI calls
}
```

### 3. Remote Method Call Flow (Add Student)

```java
// StudentServiceImpl.java - addStudent() method:

public Student addStudent(Student student) throws RemoteException {
    // 1. Validate Input
    ValidationResult result = Validation.validateStudentData(
        student.getName(),
        student.getEmail(),
        student.getCourse(),
        student.getPhone(),
        student.getAddress()
    );
    
    if (!result.isValid()) {
        throw new InvalidStudentException(result.getErrorMessage());
    }
    
    // 2. Check Business Rules
    //    - Email must be unique
    if (Database.studentEmailExists(student.getEmail())) {
        throw new StudentAlreadyExistsException(student.getEmail());
    }
    
    // 3. Perform Database Operation
    //    - JDBC insert with PreparedStatement
    //    - Returns Student with generated ID
    Student newStudent = Database.addStudent(student);
    
    // 4. Return Result
    //    - Serialized back to client
    return newStudent;
}

// Database.java - addStudent() method:

public static Student addStudent(Student student) throws SQLException {
    String sql = "INSERT INTO students (name, email, course, phone, address) " +
                 "VALUES (?, ?, ?, ?, ?)";
    
    try (Connection conn = getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql, 
                 Statement.RETURN_GENERATED_KEYS)) {
        
        pstmt.setString(1, student.getName());
        pstmt.setString(2, student.getEmail());
        pstmt.setString(3, student.getCourse());
        pstmt.setString(4, student.getPhone());
        pstmt.setString(5, student.getAddress());
        
        int affectedRows = pstmt.executeUpdate();
        
        if (affectedRows > 0) {
            // Get auto-generated ID
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                student.setId(generatedKeys.getInt(1));
            }
            return student;
        }
    }
}
```

### 4. Database Connection Pooling

```java
// Database.java - Connection Management:

public class Database {
    private static List<Connection> connectionPool = new ArrayList<>();
    private static final int POOL_SIZE = 10;
    
    public static synchronized Connection getConnection() throws SQLException {
        if (!connectionPool.isEmpty()) {
            // Return connection from pool
            return connectionPool.remove(connectionPool.size() - 1);
        }
        // Pool empty, create new connection
        return createConnection();
    }
    
    public static synchronized void returnConnection(Connection connection) {
        if (connectionPool.size() < POOL_SIZE) {
            try {
                if (connection.isValid(5)) {
                    connectionPool.add(connection);  // Return to pool
                }
            } catch (SQLException e) {
                // Close invalid connections
            }
        }
    }
}
```

---

## 📖 API Reference

### Remote Interface: `StudentService`

#### CRUD Operations:

| Method | Description | Parameters | Returns |
|--------|-------------|------------|---------|
| `addStudent(Student student)` | Add new student | Student object | Created Student with ID |
| `updateStudent(Student student)` | Update student info | Student with ID | Updated Student |
| `deleteStudent(int studentId)` | Remove student | Student ID | boolean |
| `getStudent(int studentId)` | Get student by ID | Student ID | Student object |
| `getAllStudents()` | Get all students | None | List<Student> |

#### Search Operations:

| Method | Description | Parameters | Returns |
|--------|-------------|------------|---------|
| `searchStudentByName(String name)` | Search by name | Partial/full name | List<Student> |
| `searchStudentByCourse(String course)` | Search by course | Course name | List<Student> |
| `getStudentByEmail(String email)` | Get by email | Email address | Student or null |

#### Authentication Operations:

| Method | Description | Parameters | Returns |
|--------|-------------|------------|---------|
| `login(String username, String password)` | Authenticate user | Username, password | User role ("ADMIN"/"STUDENT") |
| `isAdmin(String username)` | Check admin status | Username | boolean |

#### Statistics Operations:

| Method | Description | Parameters | Returns |
|--------|-------------|------------|---------|
| `getStudentCount()` | Get total count | None | int |
| `getStudentsByCourse()` | Get course distribution | None | List<Object[]> |

### Student Model:

```java
public class Student implements Serializable {
    private int id;
    private String name;
    private String email;
    private String course;
    private String phone;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and setters
    // Builder pattern support
}
```

---

## 🗄️ Database Schema

### Students Table:
```sql
CREATE TABLE students (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    course VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Users Table:
```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' 
        CHECK (role IN ('ADMIN', 'STUDENT')),
    student_id INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE SET NULL
);
```

### Indexes:
```sql
CREATE INDEX idx_students_name ON students(name);
CREATE INDEX idx_students_course ON students(course);
CREATE INDEX idx_students_email ON students(email);
```

---

## 🔧 Troubleshooting

### Common Issues:

#### 1. **Connection Refused (Port 1099)**
```
Error: java.rmi.ConnectException: Connection refused to port 1099
Solution: Make sure the server is running before starting the client
```

#### 2. **PostgreSQL Connection Failed**
```
Error: org.postgresql.util.PSQLException: Connection refused
Solution: 
- Check PostgreSQL service is running
- Verify database credentials in config/db.properties
- Ensure database exists
```

#### 3. **Class Not Found Exception**
```
Error: java.lang.ClassNotFoundException: org.postgresql.Driver
Solution: Ensure PostgreSQL JDBC driver is in lib/ folder
```

#### 4. **RMI Registry Already Exists**
```
Error: java.rmi.RemoteException: Port 1099 already in use
Solution: Kill existing Java processes or use a different port
```

### Enable Debug Logging:
Edit `config/db.properties`:
```properties
logging.level=DEBUG
```

### Check Logs:
```bash
# View server logs
tail -f logs/sis.log

# View client logs
tail -f logs/client.log
```

---

## 📚 Additional Resources

### RMI Documentation:
- [Oracle RMI Tutorial](https://docs.oracle.com/javase/tutorial/rmi/)
- [Java RMI Specification](https://docs.oracle.com/javase/8/docs/technotes/guides/rmi/)

### PostgreSQL Documentation:
- [PostgreSQL JDBC Driver](https://jdbc.postgresql.org/)
- [PostgreSQL SQL Syntax](https://www.postgresql.org/docs/current/sql.html)

---

## 🎯 Quick Start Summary

```bash
# 1. Setup database
./setup-database.sh

# 2. Configure database
# Edit config/db.properties

# 3. Build project
mvn clean package

# 4. Start server (Terminal 1)
./run-server.sh

# 5. Start client (Terminal 2)
./run-client.sh

# 6. Login with default admin credentials
# Username: admin
# Password: admin
```

---

## 📄 License

This project is for educational purposes and is part of the FDS (Fundamentals of Distributed Systems) course.

---

## 👨‍💻 Author

**SIS Development Team**

---

*Document generated for Student Information System - Java RMI Implementation*


---

## 🚀 **Complete Step-by-Step Setup and Execution Guide**

This section provides a comprehensive, step-by-step guide to set up and run the Student Information System from scratch.

### **Prerequisites Verification**

Before starting, ensure you have the required software installed:

```bash
# Check Java version (JDK 8 or higher required)
java -version

# Check Maven version (3.6+ required)
mvn -version

# Check PostgreSQL version (12+ required)
psql --version
```

Expected output should show versions for all three tools.

---

### **Step 1: Navigate to Project Directory**

```bash
cd "~/Desktop/fds project/FDS Project/StudentInformationSystem"
```

Verify you're in the correct directory:
```bash
pwd
ls -la
```

You should see files like `pom.xml`, `README.md`, and directories like `src/`, `config/`.

---

### **Step 2: Compile the Project**

Clean and compile the entire project:

```bash
mvn clean compile
```

**Expected Output:**
- `[INFO] BUILD SUCCESS`
- No compilation errors
- Target directory created with compiled classes

**If compilation fails:**
- Check Java version compatibility
- Ensure all dependencies are available
- Review error messages for missing imports

---

### **Step 3: Verify PostgreSQL Service**

Check if PostgreSQL is running:

```bash
sudo systemctl status postgresql
```

**Expected Output:**
- `Active: active (running)`
- PostgreSQL process information

**If PostgreSQL is not running:**
```bash
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

---

### **Step 4: Initialize Database with Sample Data**

Run the database initialization script:

```bash
./init-database.sh
```

**What this script does:**
1. Compiles the project
2. Runs `DatabaseInitializer.java`
3. Creates users table entries
4. Adds sample student data
5. Sets up authentication credentials

**Expected Output:**
```
✓ Initial users added
✓ Added X sample students
✓ Database initialization completed successfully!

Test credentials:
Admin: username=admin, password=admin123
Student: username=student, password=student123
```

**If initialization fails:**
- Check PostgreSQL connection
- Verify database credentials in `config/db.properties`
- Ensure database exists and is accessible

---

### **Step 5: Start the Server**

In your current terminal, start the RMI server:

```bash
./run-server.sh
```

**Expected Output:**
```
===========================================
Student Information System - Server
===========================================
[INFO] Database initialized successfully
[INFO] Database connection established successfully
[INFO] RMI registry created on port 1099
[INFO] Service bound successfully
[INFO] Server is ready and waiting for client connections...
[INFO] Press Ctrl+C to shutdown the server
```

**Server Status Indicators:**
- ✅ Database connection established
- ✅ RMI registry running on port 1099
- ✅ StudentService bound and ready
- ✅ Server waiting for connections

**Keep this terminal open** - the server must continue running for clients to connect.

---

### **Step 6: Choose Your Client Interface**

You can now run either the GUI client, CLI client, or both simultaneously.

#### **Option A: GUI Client (Graphical Interface)**

Open a **new terminal** and run:

```bash
./run-client.sh
```

**Expected Behavior:**
1. **Login Window Appears:**
   - Title: "Student Information System - Login"
   - Username and password fields visible
   - Login and Exit buttons
   - Test credentials displayed at bottom

2. **After Successful Login:**
   - Login window closes
   - Main application window opens
   - User interface adapts based on role (Admin/Student)

#### **Option B: CLI Client (Terminal Interface)**

Open a **new terminal** and run:

```bash
./run-client-cli.sh
```

**Expected Behavior:**
1. **Welcome Screen:**
   ```
   ============================================================
       STUDENT INFORMATION SYSTEM - TERMINAL CLIENT
   ============================================================
   Welcome to the SIS Command Line Interface!
   ```

2. **Login Prompt:**
   ```
   Please login to continue:
   Username: 
   ```

3. **Main Menu (after login):**
   ```
   ==================================================
   MAIN MENU - Logged in as: admin (ADMIN)
   ==================================================
   1. Add Student        (add)
   2. View Student       (view)
   3. Update Student     (update)
   4. Delete Student     (delete)
   5. List All Students  (list)
   6. Search Students    (search)
   7. Statistics         (stats)
   8. Help               (help)
   9. Quit               (quit/exit)
   ==================================================
   ```

---

### **Step 7: Login Credentials**

Use these pre-configured credentials for authentication:

#### **Admin User (Full Access)**
- **Username:** `admin`
- **Password:** `admin123`
- **Permissions:** 
  - ✅ Add new students
  - ✅ Update student information
  - ✅ Delete students
  - ✅ View all students
  - ✅ Search students
  - ✅ View statistics

#### **Student User (Read-Only Access)**
- **Username:** `student`
- **Password:** `student123`
- **Permissions:**
  - ❌ Cannot add students
  - ❌ Cannot update students
  - ❌ Cannot delete students
  - ✅ View all students
  - ✅ Search students
  - ✅ View statistics

---

### **Step 8: Using the Applications**

#### **GUI Client Features:**

1. **Login Process:**
   - Enter username and password
   - Click "Login" or press Enter
   - System authenticates against database
   - Main application opens on success

2. **Main Application Interface:**
   - **Header:** Shows current user and role
   - **Search Panel:** Multi-type search functionality
   - **Form Panel:** Student information entry/editing
   - **Table Panel:** List view of all students
   - **Status Bar:** Operation feedback

3. **Student Management:**
   - **Add:** Fill form and click "Add" (Admin only)
   - **Update:** Select student from table, modify form, click "Update" (Admin only)
   - **Delete:** Select student, click "Delete", confirm (Admin only)
   - **View:** Click any row in the table to view details
   - **Search:** Use search panel with different criteria

#### **CLI Client Features:**

1. **Navigation:**
   - Use numbers (1-9) or command names (add, view, etc.)
   - Type `help` for available commands
   - Type `quit` or `exit` to close

2. **Student Operations:**
   ```bash
   # Add a new student (Admin only)
   Enter your choice: add
   Name: John Doe
   Email: john.doe@university.edu
   Course: Computer Science
   Phone: 123-456-7890
   Address: 123 Main Street
   
   # Search students
   Enter your choice: search
   1. Search by Name
   2. Search by Course  
   3. Search by Email
   Choose search type (1-3): 1
   Enter search term: John
   ```

3. **View Statistics:**
   ```bash
   Enter your choice: stats
   
   --- SYSTEM STATISTICS ---
   Total Students: 8
   
   Students by Course:
   ----------------------------------------
   Course                    Count
   ----------------------------------------
   Computer Science          3
   Mathematics              2
   Physics                  2
   Chemistry                1
   ```

---

### **Step 9: System Status Verification**

Check that all components are running properly:

```bash
# Check running processes (in a new terminal)
ps aux | grep java

# Check server logs
tail -f logs/sis.log

# Check database connections
psql -U postgres -d postgres -c "SELECT count(*) FROM students;"
```

**Expected Status:**
- ✅ **PostgreSQL:** Database service active
- ✅ **RMI Server:** Running on port 1099
- ✅ **GUI Client:** Login window visible or main app running
- ✅ **CLI Client:** Interactive menu available

---

### **Step 10: Testing the System**

#### **Test Scenario 1: Admin Operations**

1. **Login as Admin:**
   - Username: `admin`
   - Password: `admin123`

2. **Add a New Student:**
   - Name: "Test Student"
   - Email: "test@university.edu"
   - Course: "Engineering"
   - Phone: "555-0123"
   - Address: "Test Address"

3. **Verify Addition:**
   - Check student appears in list
   - Note the generated ID
   - Verify all fields are saved correctly

4. **Update Student:**
   - Select the test student
   - Modify the course to "Computer Engineering"
   - Save changes
   - Verify update in list

5. **Search Functionality:**
   - Search by name: "Test"
   - Search by course: "Engineering"
   - Search by email: "test@university.edu"

6. **Delete Student:**
   - Select test student
   - Delete with confirmation
   - Verify removal from list

#### **Test Scenario 2: Student Access**

1. **Login as Student:**
   - Username: `student`
   - Password: `student123`

2. **Verify Read-Only Access:**
   - View student list (should work)
   - Try to add student (should be disabled/denied)
   - Try to update student (should be disabled/denied)
   - Try to delete student (should be disabled/denied)
   - Search functionality (should work)

#### **Test Scenario 3: Multiple Clients**

1. **Run Both Interfaces:**
   - Keep GUI client open
   - Start CLI client in another terminal
   - Login with different users

2. **Test Data Synchronization:**
   - Add student in GUI (as admin)
   - Check if visible in CLI (refresh/list)
   - Modify student in CLI
   - Verify changes appear in GUI

---

### **Step 11: Shutdown Procedure**

When finished testing, shut down components in this order:

1. **Close Client Applications:**
   - GUI: Click logout or close window
   - CLI: Type `quit` or `exit`

2. **Stop Server:**
   - In server terminal: Press `Ctrl+C`
   - Wait for graceful shutdown message

3. **Optional - Stop PostgreSQL:**
   ```bash
   sudo systemctl stop postgresql
   ```

---

### **Quick Command Reference**

| Action | Command |
|--------|---------|
| **Compile Project** | `mvn clean compile` |
| **Initialize Database** | `./init-database.sh` |
| **Start Server** | `./run-server.sh` |
| **Start GUI Client** | `./run-client.sh` |
| **Start CLI Client** | `./run-client-cli.sh` |
| **View Server Logs** | `tail -f logs/sis.log` |
| **Check PostgreSQL** | `sudo systemctl status postgresql` |

---

### **Troubleshooting Common Issues**

#### **Issue 1: GUI Window Not Visible**
**Symptoms:** CLI works but GUI doesn't appear
**Solutions:**
- Check if window is minimized in taskbar
- Try Alt+Tab to cycle through windows
- Verify DISPLAY environment variable (Linux)
- Use CLI as alternative

#### **Issue 2: Connection Refused**
**Symptoms:** `Connection refused to port 1099`
**Solutions:**
- Ensure server is running first
- Check if port 1099 is available
- Verify firewall settings
- Check RMI configuration in `config/db.properties`

#### **Issue 3: Database Connection Failed**
**Symptoms:** PostgreSQL connection errors
**Solutions:**
- Verify PostgreSQL service is running
- Check database credentials in `config/db.properties`
- Ensure database exists
- Test connection manually with `psql`

#### **Issue 4: Authentication Failed**
**Symptoms:** Invalid credentials message
**Solutions:**
- Run `./init-database.sh` to create users
- Verify credentials: admin/admin123, student/student123
- Check users table in database
- Ensure database initialization completed successfully

#### **Issue 5: Compilation Errors**
**Symptoms:** Maven build failures
**Solutions:**
- Check Java version (JDK 8+ required)
- Verify Maven installation
- Clean and retry: `mvn clean compile`
- Check for missing dependencies

---

### **System Architecture Summary**

```
┌─────────────────┐    RMI Calls    ┌─────────────────┐    JDBC    ┌─────────────────┐
│   GUI Client    │◄──────────────►│   RMI Server    │◄─────────►│   PostgreSQL    │
│  (LoginFrame)   │                │  (ServerMain)   │            │   Database      │
│ (MainAppFrame)  │                │(StudentService) │            │  (students,     │
└─────────────────┘                └─────────────────┘            │   users tables) │
                                                                   └─────────────────┘
┌─────────────────┐    RMI Calls           ▲
│   CLI Client    │◄───────────────────────┘
│  (ClientCLI)    │
└─────────────────┘
```

**Data Flow:**
1. Client authenticates via RMI call
2. Server validates against PostgreSQL users table
3. Client performs CRUD operations via RMI
4. Server processes requests and updates PostgreSQL
5. Results serialized and returned to client

---

**🎉 Congratulations!** Your Student Information System is now fully operational with both GUI and CLI interfaces, complete authentication, and PostgreSQL database integration.