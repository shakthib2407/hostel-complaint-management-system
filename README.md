# Smart Hostel Complaint Management System

**B.Tech Artificial Intelligence and Data Science Project**  
*A Web-Based Digital Grievance Redressal Platform with Integrated Java Multinomial Naive Bayes Machine Learning Text Classification*

---

## 1. Project Overview

Traditional college hostel complaint registers rely on physical paper logs, leading to lost grievance records, delayed maintenance responses, lack of student tracking transparency, and inefficient departmental routing.

The **Smart Hostel Complaint Management System** is a centralized, digital web application that modernizes hostel facility grievance redressal. It enables students to submit and track room/facility issues in real-time, while administrators review, assign, prioritize, and resolve grievances. Crucially, the platform features a native **Java-based Multinomial Naive Bayes Machine Learning Classifier** that parses the student's textual complaint description and automatically predicts the appropriate complaint category (e.g., Electrical, Plumbing, Cleaning, Internet, Food, Room Maintenance, Security) and routes it to the designated maintenance department.

---

## 2. Key Features

### A. Student Features
- **Secure Authentication**: Session-based login with PBKDF2 cryptographic password hashing.
- **Student Dashboard**: Live KPI metrics (Total Submitted, Pending Review, In Progress, Resolved) dynamically calculated from MySQL records.
- **AI-Powered Complaint Registration**:
  - Title, description, block, and room input.
  - Option to **Auto-Detect Category via AI** (Multinomial Naive Bayes) or manually select.
  - Generates unique complaint code: `HMC-YYYY-XXXX` (e.g. `HMC-2026-0001`).
- **Real-Time Visual Tracking Timeline**:
  $$\text{SUBMITTED} \longrightarrow \text{UNDER REVIEW} \longrightarrow \text{ASSIGNED} \longrightarrow \text{IN PROGRESS} \longrightarrow \text{RESOLVED} \longrightarrow \text{CLOSED}$$
- **Audit History**: Transparent tracking of every status update, timestamps, and administrator remarks.
- **In-App Notifications**: Real-time alerts when administrators change complaint statuses or record resolutions.

### B. Administrator Features
- **Central Operations Dashboard**: 6 real-time KPI metrics, including Urgent escalations and pending backlogs.
- **Interactive Visualizations**:
  - Category distribution donut chart (AI predicted categories).
  - Lifecycle workflow status distribution bar chart.
- **Complaint Directory & Multi-Parameter Filtering**:
  - Search by Complaint ID, student name, roll number, or room.
  - Filter by Category, Status, and Priority level.
- **Grievance Resolution & Routing**:
  - Review AI-predicted category and confidence percentage.
  - Manually validate or override category.
  - Change priority (Low, Medium, High, Urgent).
  - Assign maintenance department (Electrical, Plumbing, Housekeeping, IT, etc.) and specific technician/staff.
  - Record progress remarks and final resolution descriptions.
- **Analytical Reports & CSV Export**:
  - Full grievance breakdown tables.
  - One-click export of complaints to downloadable CSV format.
- **Machine Learning Evaluation Dashboard**:
  - Real-time empirical evaluation of the Naive Bayes model.
  - Live display of Accuracy, Macro Precision, Macro Recall, Macro F1-score, and a complete Confusion Matrix.

---

## 3. Technology Stack

| Layer | Technologies Used |
|---|---|
| **Frontend** | HTML5, CSS3, Vanilla JavaScript, Responsive Dashboard Grid, HTML5 Canvas Charts |
| **Backend** | Java 17 / 21 LTS, Java Servlets 6.0, JSP 3.1, JSTL 3.0 (Jakarta EE 10 compliant) |
| **Servlet Container** | Apache Tomcat 10.1+ (or Standalone Built-in AppServer runner) |
| **Database** | MySQL 8.x, JDBC with PreparedStatements & Transactions |
| **Machine Learning** | Pure Java Multinomial Naive Bayes Text Classification, NLP Preprocessing, Laplace Smoothing |
| **Build & Dependencies** | Apache Maven 3.8+ / Standard JDK Toolchain |

---

## 4. Object-Oriented Programming (OOP) Implementation

This project strictly adheres to Object-Oriented Programming principles:

1. **Encapsulation**:
   - Entities (`User`, `Student`, `Administrator`, `Complaint`, `Notification`) encapsulate private state with getters, setters, and immutable builders.
2. **Inheritance**:
   - `Student extends User` and `Administrator extends User`, inheriting common credentials and audit properties.
3. **Polymorphism**:
   - Abstract methods on `User` (`canManageComplaints()`, `canSubmitComplaints()`, `getRoleTitle()`) are implemented polymorphically by `Student` and `Administrator`.
   - Polymorphic row mapping in `UserDAO`.
4. **Abstraction**:
   - Clear contract separation using interfaces (`IUserDAO`, `IComplaintDAO`, `INotificationDAO`, `IComplaintService`, `IAuthService`).
5. **Exception Handling**:
   - Specific custom application exceptions (`DatabaseException`, `ValidationException`, `UnauthorizedAccessException`).
6. **Collections Framework**:
   - Extensive usage of `List`, `Map`, `Set`, `LinkedHashMap`, and stream operations across the NLP pipeline and data layer.

---

## 5. Machine Learning Text Classification Details

### Mathematical Formulation
The classifier models the probability that a complaint document $d = (w_1, w_2, \ldots, w_m)$ belongs to category $C_k \in \{ \text{Electrical, Plumbing, Cleaning, Internet, Food, Room Maintenance, Security, Other} \}$.

1. **Prior Probability**:
   $$P(C_k) = \frac{N_{C_k}}{N}$$
2. **Likelihood with Laplace Smoothing ($\alpha = 1.0$)**:
   $$P(w_i \mid C_k) = \frac{\text{count}(w_i, C_k) + \alpha}{\sum_{w \in V} \text{count}(w, C_k) + \alpha \cdot |V|}$$
3. **Posterior Log-Probability (preventing arithmetic underflow)**:
   $$\log P(C_k \mid d) = \log P(C_k) + \sum_{i=1}^m \log P(w_i \mid C_k)$$
4. **Softmax Posterior Confidence Score**:
   $$P(C_k \mid d) = \frac{\exp(\log P(C_k \mid d) - \max_j \log P(C_j \mid d))}{\sum_c \exp(\log P(C_c \mid d) - \max_j \log P(C_j \mid d))}$$

### NLP Preprocessing Pipeline
`TextPreprocessor.java` performs:
1. Lowercase normalization.
2. Non-alphanumeric punctuation removal (`[^a-z0-9\\s]`).
3. Whitespace tokenization.
4. Stop word removal (filtering conversational English stopwords).
5. Minimum length token filtering ($\ge 2$ characters).

---

## 6. Database Setup Instructions (MySQL 8.x)

### Step 1: Open MySQL CLI or MySQL Workbench
Log in as root:
```bash
mysql -u root -p
```

### Step 2: Initialize Database Schema
Execute the schema creation script:
```bash
mysql -u root -p < schema.sql
```
This creates the database `hostelcomplaintdb` and all tables:
- `users`
- `departments`
- `categories`
- `complaints`
- `complaintstatushistory`
- `notifications`

### Step 3: Populate Sample Seed Data
Execute the seed script:
```bash
mysql -u root -p hostelcomplaintdb < sample-data.sql
```

### Step 4: Verify Database Connection Configuration
Open `src/main/resources/application.properties` and verify your local MySQL credentials:
```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/hostelcomplaintdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
db.username=root
db.password=root
```

---

## 7. Pre-Seeded Sample Accounts

| Role | Name | Email | Password |
|---|---|---|---|
| **Administrator** | Chief Warden Dr. R. Raman | `admin@hostel.edu` | `admin123` |
| **Student 1** | Tharun K. (Block A, Rm 304) | `tharun@student.edu` | `student123` |
| **Student 2** | Priya Sharma (Block B, Rm 215) | `priya@student.edu` | `student123` |

*Passwords are stored as cryptographic PBKDF2-HMAC-SHA256 salted hashes. Never in plaintext.*

---

## 8. How to Run the Application

You can run this application using **either** of two methods:

### Method A: Standalone Quick Runner (Instant - Recommended for Viva/Demo)
The project includes an embedded runner (`AppServer.java`) requiring only JDK 21:
1. Double-click `run-server.bat` (or execute from terminal):
   ```powershell
   & "C:\Program Files\Java\jdk-21.0.10\bin\java.exe" -cp "target\classes;src\main\resources" com.hostel.complaint.AppServer
   ```
2. Open your web browser at:
   ```
   http://localhost:8080/
   ```
3. Use the quick-fill buttons or sign in with the pre-seeded credentials.

### Method B: Standard Apache Tomcat 10.1 & Maven Deployment
1. Build the WAR package using Maven:
   ```bash
   mvn clean package
   ```
2. The compiled artifact will be generated at:
   ```
   target/hostel-complaint-system.war
   ```
3. Copy `hostel-complaint-system.war` to your Apache Tomcat 10.1 `webapps/` directory:
   ```bash
   cp target/hostel-complaint-system.war /path/to/tomcat10/webapps/
   ```
4. Start Tomcat (`bin/startup.bat` or `bin/catalina.sh run`).
5. Access the application in your browser:
   ```
   http://localhost:8080/hostel-complaint-system/
   ```

---

## 9. Running Automated Tests & ML Evaluation

### Run Complete Test Suite (34 Automated Tests)
Double-click `run-tests.bat` or run:
```powershell
& "C:\Program Files\Java\jdk-21.0.10\bin\java.exe" -cp "target\classes;src\main\resources" com.hostel.complaint.util.StandaloneTestRunner
```
*Tests cover: NLP tokenization, Naive Bayes prediction, lifecycle state transitions, password cryptography, input sanitization, OOP polymorphism, and empirical model evaluation.*

### Run Standalone Machine Learning Evaluation
Double-click `run-eval-ml.bat` or run:
```powershell
& "C:\Program Files\Java\jdk-21.0.10\bin\java.exe" -cp "target\classes;src\main\resources" com.hostel.complaint.ml.ModelEvaluator
```

### Measured Out-of-Sample Performance Summary:
- **Total Test Samples**: 32 (from 80/20 stratified split)
- **Measured Accuracy**: **71.88%**
- **Macro Precision**: **78.12%**
- **Macro Recall**: **71.88%**
- **Macro F1-Score**: **70.49%**
- **Confusion Matrix**: Output generated across all 8 classes.

---

## 10. Project Directory Structure

```
Hostal Complaince Mangement System/
├── pom.xml                               # Maven project configuration (Jakarta EE 10)
├── schema.sql                            # MySQL 8.x database schema definition
├── sample-data.sql                       # Seed data for users, departments & complaints
├── application.properties.example        # Configuration template
├── run-server.bat                        # Standalone web server launcher
├── run-tests.bat                         # Automated test runner launcher
├── run-eval-ml.bat                       # Standalone ML evaluation launcher
├── README.md                             # Comprehensive project documentation
├── .gitignore                            # Version control ignore rules
├── src/
│   ├── main/
│   │   ├── java/com/hostel/complaint/
│   │   │   ├── AppServer.java            # Standalone HTTP server runner
│   │   │   ├── model/                    # Domain entities (OOP Encapsulation & Inheritance)
│   │   │   │   ├── User.java             # Abstract user base class
│   │   │   │   ├── Student.java          # Student subclass
│   │   │   │   ├── Administrator.java    # Administrator subclass
│   │   │   │   ├── Complaint.java        # Core complaint entity
│   │   │   │   ├── ComplaintStatus.java  # Lifecycle state enum with transition logic
│   │   │   │   ├── ComplaintCategory.java# Category enum with department mapping
│   │   │   │   ├── ComplaintPriority.java# Priority enum
│   │   │   │   ├── ComplaintStatusHistory.java # Audit trail entity
│   │   │   │   └── Notification.java     # In-app alert entity
│   │   │   ├── dao/                      # Data Access Objects (JDBC PreparedStatements)
│   │   │   │   ├── IUserDAO.java & UserDAO.java
│   │   │   │   ├── IComplaintDAO.java & ComplaintDAO.java
│   │   │   │   └── INotificationDAO.java & NotificationDAO.java
│   │   │   ├── service/                  # Business Logic & Transaction Management
│   │   │   │   ├── IAuthService.java & AuthService.java
│   │   │   │   ├── IComplaintService.java & ComplaintService.java
│   │   │   │   └── NotificationService.java
│   │   │   ├── controller/               # Jakarta Servlets
│   │   │   │   ├── LoginServlet.java
│   │   │   │   ├── LogoutServlet.java
│   │   │   │   ├── StudentDashboardServlet.java
│   │   │   │   ├── SubmitComplaintServlet.java
│   │   │   │   ├── StudentComplaintDetailsServlet.java
│   │   │   │   ├── StudentComplaintsListServlet.java
│   │   │   │   ├── NotificationServlet.java
│   │   │   │   ├── AdminDashboardServlet.java
│   │   │   │   ├── AdminComplaintManagementServlet.java
│   │   │   │   ├── AdminComplaintDetailsServlet.java
│   │   │   │   ├── ReportServlet.java
│   │   │   │   └── MLEvaluationServlet.java
│   │   │   ├── ml/                       # Pure Java Machine Learning Module
│   │   │   │   ├── TextPreprocessor.java
│   │   │   │   ├── MultinomialNaiveBayesClassifier.java
│   │   │   │   ├── ClassificationResult.java
│   │   │   │   ├── EvaluationMetrics.java
│   │   │   │   └── ModelEvaluator.java
│   │   │   ├── filter/                   # Security Filters
│   │   │   │   └── AuthenticationFilter.java
│   │   │   └── util/                     # Utilities & Exceptions
│   │   │       ├── DatabaseConnection.java
│   │   │       ├── PasswordUtil.java
│   │   │       ├── ValidationUtil.java
│   │   │       ├── DataSeeder.java
│   │   │       ├── StandaloneTestRunner.java
│   │   │       ├── DatabaseException.java
│   │   │       ├── ValidationException.java
│   │   │       └── UnauthorizedAccessException.java
│   │   ├── resources/
│   │   │   ├── application.properties    # Active configuration
│   │   │   └── ml/
│   │   │       └── training-data.csv     # 160+ sample labeled complaint dataset
│   │   └── webapp/
│   │       ├── WEB-INF/web.xml           # Servlet 6.0 deployment descriptor
│   │       ├── index.jsp                 # Gateway redirect
│   │       ├── login.jsp                 # Dual-role authentication page
│   │       ├── student/                  # Student portal views
│   │       │   ├── dashboard.jsp
│   │       │   ├── submit-complaint.jsp
│   │       │   ├── my-complaints.jsp
│   │       │   ├── complaint-details.jsp
│   │       │   └── notifications.jsp
│   │       ├── admin/                    # Administrator operations views
│   │       │   ├── dashboard.jsp
│   │       │   ├── manage-complaints.jsp
│   │       │   ├── complaint-details.jsp
│   │       │   ├── reports.jsp
│   │       │   └── ml-evaluation.jsp
│   │       └── assets/
│   │           ├── css/style.css         # Modern design system stylesheet
│   │           └── js/
│   │               ├── main.js           # Client interactions script
│   │               └── charts.js         # Native canvas chart engine
│   └── test/java/com/hostel/complaint/   # Automated Unit & Security Tests
│       ├── ml/TextPreprocessorTest.java
│       ├── ml/NaiveBayesClassifierTest.java
│       ├── service/StatusTransitionTest.java
│       └── security/PasswordUtilTest.java
```

---

## 11. College Project Demonstration / Viva Checklist

For a successful project evaluation review:
1. **Show Architecture & Tech Stack**: Explain Java 21, Jakarta Servlets, JSP, MySQL 8.x, and the pure Java Naive Bayes classifier.
2. **Demonstrate Automated Test Suite**: Run `run-tests.bat` to show all 34 unit, security, and ML tests passing.
3. **Show ML Evaluation**: Run `run-eval-ml.bat` or navigate to `/admin/ml-evaluation` to present the empirical accuracy, precision, recall, F1, and Confusion Matrix.
4. **Student Workflow**:
   - Log in as `tharun@student.edu`.
   - Register a complaint (e.g. *"Tube light in room 304 is flickering and switch sparked"*).
   - Show how the Naive Bayes model automatically predicts **Electrical** and displays confidence.
   - Show unique complaint code generation (`HMC-2026-XXXX`).
   - Track complaint with the visual timeline.
5. **Administrator Workflow**:
   - Log in as `admin@hostel.edu`.
   - View updated dashboard metrics and category/status charts.
   - Locate the student's complaint in the Complaint Directory.
   - Review AI predicted category, validate it, set priority to **Urgent**, assign to **Electrical Maintenance**, and change status to **In Progress** with remarks.
   - Mark as **Resolved** with resolution notes.
6. **Notification Verification**:
   - Log back in as `tharun@student.edu`.
   - Inspect the in-app notification alert confirming the administrator's updates and remarks.
