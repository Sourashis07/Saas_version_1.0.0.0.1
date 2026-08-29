# 🌐 CollabSphere — Enterprise Team Collaboration & Work Management System

[![Java](https://img.shields.io/badge/Java-8%2B-orange.svg)](https://www.oracle.com/java/)
[![Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue.svg)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![FlatLaf](https://img.shields.io/badge/UI%20Theme-FlatLaf%203.6.1-purple.svg)](https://www.formdev.com/flatlaf/)
[![MySQL](https://img.shields.io/badge/Database-MySQL%208.0-lightgrey.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**CollabSphere** is a feature-rich, desktop-based team collaboration, project management, and code review application built with Java Swing and FlatLaf, backed by MySQL database persistence. Designed for software engineering teams, academic groups, and project managers, CollabSphere unifies workspace organization, task tracking, team communication, code versioning, and user profile management into a single intuitive desktop experience.

---

## 📌 Table of Contents

- [Overview & Objectives](#-overview--objectives)
- [Core Features](#-core-features)
- [System Architecture & Tech Stack](#-system-architecture--tech-stack)
- [Project Directory Structure](#-project-directory-structure)
- [Database Schema & Setup](#-database-schema--setup)
- [Installation & Getting Started](#-installation--getting-started)
- [How to Run](#-how-to-run)
- [User Workflow Guide](#-user-workflow-guide)
- [Future Enhancements](#-future-enhancements)
- [License](#-license)

---

## 🎯 Overview & Objectives

In modern development environments, teams often struggle with fragmented tools — using separate applications for task tracking, team announcements, code storage, and profile management. 

**CollabSphere** solves this by providing a unified, self-hosted desktop workstation that brings together:
1. **Centralized Team Spaces**: Organization into independent teams with role-based permissions (Leaders and Members) accessible via secure unique team join codes.
2. **Agile Task & Work Assignment**: Complete lifecycle tracking of personal tasks and team assignments with interactive calendar scheduling.
3. **Repository & Code Review Workflow**: GitHub-inspired code repository management with folder access security, line comments, and pull-request style approval mechanisms (`PENDING`, `APPROVED`, `REJECTED`).
4. **Interactive Profile & Work History**: Comprehensive user portfolios including biography, work experience, education history, and skill listings.
5. **Real-time Activity Audit**: System-wide event logging recording actions, updates, code submissions, and member updates across teams.

---

## ✨ Core Features

### 🔐 1. Authentication & Session Management
- **User Registration & Login**: Secure account creation with username, email, and password validation.
- **Persistent Sessions**: User identity propagation across dashboard panels, team views, and task assignments.

### 👥 2. Team Workspaces & Member Management
- **Create & Join Teams**: Team leaders can initialize teams, which automatically generate a unique 6-character code (e.g., `T000001`) for members to join seamlessly.
- **Role-Based Access Control (RBAC)**: Distinct permissions for **Team Leaders** (assign tasks, review code, post announcements, manage members) and **Team Members**.
- **Announcements Board**: Team broadcast feed for posting notices and important updates.

### 📋 3. Task & Assignment Management
- **Personal & Team Tasks**: Separate views for "My Tasks" and "Assigned Tasks".
- **Status Lifecycle Tracking**: Update tasks through `PENDING`, `IN_PROGRESS`, and `COMPLETED` states.
- **Interactive Calendar View**: Custom Swing Month Calendar rendering due dates, deadlines, and task counts visually per day.

### 💻 4. Code Repositories & Review System
- **Repository Management**: Group code files into structured project repositories.
- **Folder Structure & Access Control**: Create custom directory trees with granular read/write permissions per folder.
- **Code File Viewer & Reviewer**: View syntax-highlighted source code (Java, Python, JS, C++, SQL, HTML/CSS).
- **Approval Workflow**: Leaders can review submitted code files, leave review comments, and set statuses (`PENDING`, `APPROVED`, `REJECTED`).

### 👤 5. User Profiles & Professional Portfolio
- **Basic Info & Bio**: Custom user handle, contact email, job title, and personal summary.
- **Work Experience**: Track employment history, job titles, company names, start/end dates, and job descriptions.
- **Education Record**: Log academic background, institutions, degrees, fields of study, and graduation years.
- **Skills Matrix**: Add and update technical skills dynamically.

### 📊 6. Activity Log & Audit Trail
- System-wide activity stream tracking timestamped user actions, profile changes, task updates, and team events.

---

## 🛠️ System Architecture & Tech Stack

CollabSphere is architected using the **MVC (Model-View-Controller / DAO)** pattern for strong separation of concerns, high code maintainability, and clean database abstraction.

| Layer | Technologies & Frameworks | Description |
| :--- | :--- | :--- |
| **GUI / Presentation** | Java Swing, FlatLaf 3.6.1 | Modern, responsive desktop UI with custom title bar styling & native look-and-feel. |
| **Business Logic** | Java 8+ (Standard Edition) | Core application routing, session management, and state logic. |
| **Data Access (DAO)** | JDBC (Java Database Connectivity) | Plain Old Java Objects (POJOs) mapping SQL queries to model instances cleanly. |
| **Database** | MySQL 8.0+ | Relational database storing users, teams, repositories, tasks, code files, and profiles. |
| **Driver** | `mysql-connector-j-9.4.0.jar` | MySQL official JDBC connector. |

---

## 📂 Project Directory Structure

```
CollabSphere-JavaSoftware/
├── .idea/                           # IntelliJ IDEA configuration files
├── src/
│   └── com/collabsphere/
│       ├── Main.java                # Main entry point launching Swing GUI
│       ├── dao/                     # Data Access Objects (SQL Persistence)
│       │   ├── ActivityDAO.java
│       │   ├── AnnouncementDAO.java
│       │   ├── AssignmentDAO.java
│       │   ├── CodeDAO.java
│       │   ├── EducationDAO.java
│       │   ├── FolderAccessDAO.java
│       │   ├── FolderDAO.java
│       │   ├── RepositoryDAO.java
│       │   ├── TaskDAO.java
│       │   ├── TeamDAO.java
│       │   ├── TeamMemberDAO.java
│       │   ├── UserDAO.java
│       │   ├── UserProfileDAO.java
│       │   ├── WorkAssignmentDAO.java
│       │   └── WorkExperienceDAO.java
│       ├── model/                   # Data Models / Entity POJOs
│       │   ├── Activity.java
│       │   ├── Announcement.java
│       │   ├── Assignment.java
│       │   ├── CodeFile.java
│       │   ├── Education.java
│       │   ├── Folder.java
│       │   ├── FolderAccess.java
│       │   ├── Repository.java
│       │   ├── Task.java
│       │   ├── Team.java
│       │   ├── TeamMember.java
│       │   ├── User.java
│       │   ├── UserProfile.java
│       │   ├── WorkAssignment.java
│       │   └── WorkExperience.java
│       ├── ui/                      # Swing FlatLaf Graphical User Interface
│       │   ├── AppUI.java           # Authentication & Landing Frame
│       │   ├── AuthUI.java          # Login / Registration Panels
│       │   ├── DashboardUI.java     # Main Workstation Dashboard
│       │   ├── ProfileUI.java       # User Profile & Portfolio Editor
│       │   ├── TasksUI.java         # Task Management & Calendar Panel
│       │   └── TeamViewUI.java      # Team Space, Code Review & Assignments View
│       └── util/
│           └── DBUtil.java          # JDBC Database Connection Manager
├── database_setup.sql              # Core Database Initialization Script
├── updated_tables.sql              # Repository & Assignment Schema Extensions
├── fixed_tables.sql                # Additional Schema Patch Scripts
├── additional_tables.sql           # Activity & Access Extensions
├── folder_structure.sql            # Directory & Access Control Tables
├── profile_table.sql               # Profile Information Schema
├── tasks_table.sql                 # Task Schema Initialization
├── updated_profile_tables.sql      # Extended Profile Schema
├── work_assignment_tables.sql      # Work Assignment Table Definition
├── work_education_tables.sql       # Work History & Education Tables
├── collab_sphere2.iml              # IDE Module Specification
└── README.md                       # Project Documentation
```

---

## 🗄️ Database Schema & Setup

The application uses MySQL relational tables connected via strict foreign key relationships and cascade deletion rules:

- `users` — Account credentials and basic metadata.
- `teams` — Team names, leader mapping, and unique team join codes (`team_code`).
- `team_members` — Team membership mappings and roles (`LEADER`, `MEMBER`).
- `activities` — Activity log audit records.
- `repositories` & `code_files` — Code repository files, contents, status, and comments.
- `folders` & `folder_access` — Hierarchical folder structure and permissions.
- `assignments` & `work_assignments` — Team work assignments and member submissions.
- `tasks` — Individual personal tasks and deadlines.
- `announcements` — Team broadcast notices.
- `user_profiles`, `work_experience`, `education` — Resume and profile details.

### SQL Database Setup Instructions

1. Start your local **MySQL Server** instance (e.g., via MySQL Workbench, XAMPP, or MySQL CLI).
2. Open your MySQL client and execute the SQL setup scripts in order:

```sql
CREATE DATABASE IF NOT EXISTS collabsphere;
USE collabsphere;
```

Run the schema files located in the project root:
- `database_setup.sql`
- `updated_tables.sql`
- `fixed_tables.sql`
- `additional_tables.sql`
- `folder_structure.sql`
- `profile_table.sql`
- `tasks_table.sql`
- `updated_profile_tables.sql`
- `work_assignment_tables.sql`
- `work_education_tables.sql`

---

## 🚀 Installation & Getting Started

### Prerequisites

- **Java Development Kit (JDK)**: JDK 8 or higher (JDK 17 or JDK 21 recommended).
- **Database**: MySQL 8.0 or compatible DBMS.
- **Dependencies (JARs)**:
  - `mysql-connector-j-9.4.0.jar`
  - `flatlaf-3.6.1.jar` / `flatlaf-demo-3.6.1.jar`

---

## 🏃 How to Run

### Method 1: Using IntelliJ IDEA / Eclipse

1. Clone or open the `CollabSphere-JavaSoftware` folder in IntelliJ IDEA / Eclipse.
2. Ensure `mysql-connector-j-9.4.0` and `flatlaf-3.6.1` JAR files are added to your project's **Libraries / Classpath**.
3. Update `DBUtil.java` ([DBUtil.java](file:///c:/Users/soura/OneDrive/Desktop/collabsphere/CollabSphere-JavaSoftware/src/com/collabsphere/util/DBUtil.java)) with your local MySQL credentials:
   ```java
   private static final String URL = "jdbc:mysql://localhost:3306/collabsphere?useSSL=false&serverTimezone=UTC";
   private static final String USER = "your_mysql_username";
   private static final String PASSWORD = "your_mysql_password";
   ```
4. Run `com.collabsphere.Main`.

### Method 2: Command Line (javac & java)

1. Compile the project sources:
   ```bash
   javac -cp "lib/*;src" -d bin src/com/collabsphere/Main.java
   ```
2. Run the application:
   ```bash
   java -cp "lib/*;bin" com.collabsphere.Main
   ```

---

## 📖 User Workflow Guide

1. **Launch & Authenticate**: Open CollabSphere, register a new account on the Auth screen, and log in.
2. **Create / Join Team**:
   - Navigate to the **Teams** tab.
   - Click **Create Team** to start a new group (a unique code like `T000001` will be generated).
   - Or click **Join Team** and enter your leader's 6-character team code.
3. **Manage Work & Tasks**:
   - Go to **Tasks** tab to add personal tasks with due dates.
   - View scheduled tasks highlighted on the right-hand **Calendar Widget**.
4. **Code Collaboration**:
   - Open a team workspace, click **Code**, and create a repository.
   - Upload code files, assign folders, write review comments, and submit for approval.
   - Team leaders can view code submissions and set status to `APPROVED` or `REJECTED`.
5. **Build Portfolio**:
   - Go to the **Profile** tab to add job experience, academic education, and key skills.

---

## 🔮 Future Enhancements

- 💬 **Real-time Chat & Direct Messaging**: WebSockets / Socket-based instant team chat channels.
- 🐙 **Native Git Integration**: Direct clone/push integration with GitHub/GitLab APIs.
- 🎨 **Custom Theme Switcher**: Toggle between FlatLaf Light, FlatLaf Dark, Mac OS, and IntelliJ themes.
- 🔔 **Desktop Notifications**: System tray pop-ups for upcoming task deadlines and code review updates.

---

## 📜 License

This project is licensed under the [MIT License](LICENSE) — free for academic, personal, and commercial software collaboration.
