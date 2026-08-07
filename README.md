# TaskPulse AI

TaskPulse AI is an enterprise workforce productivity and project management platform designed to help organizations manage projects, monitor employee performance, track sprint progress, and improve overall delivery efficiency. The system provides a centralized workspace where project managers, team leads, developers, analysts, and administrators can collaborate throughout the project lifecycle.

The platform combines a Spring Boot backend, Python-based AI services, and analytics dashboards to provide real-time visibility into project execution, workload distribution, sprint health, and delivery risks. Instead of relying on manual reporting, TaskPulse AI converts day-to-day project activities into meaningful business insights that support better planning and decision-making. :contentReference[oaicite:0]{index=0}

---

# Project Objectives

The primary objective of TaskPulse AI is to build a centralized platform that enables organizations to manage projects more efficiently through real-time monitoring, intelligent workload distribution, and predictive analytics.

The system focuses on:

- Real-time project tracking
- Sprint planning and execution
- Employee productivity monitoring
- AI-based risk prediction
- Smart workload balancing
- Blocker management
- Performance analytics
- Management dashboards
- Secure role-based access
- Scalable enterprise architecture

:contentReference[oaicite:1]{index=1}

---

# Key Features

## Authentication & Authorization

- Secure Login
- JWT Authentication
- Role-Based Access Control
- Password Encryption
- User Management

## Employee & Team Management

- Employee Profiles
- Department Management
- Team Assignment
- Reporting Manager Configuration
- Capacity Management

## Project Management

- Create and Manage Projects
- Client Information
- Project Timeline
- Project Status Tracking
- Priority Management

## Sprint Management

- Sprint Planning
- Sprint Goals
- Sprint Capacity
- Sprint Timeline
- Sprint Progress

## Task Management

- Task Creation
- Task Assignment
- Priority Management
- Complexity Tracking
- Dependencies
- Status Updates

## Work Log Management

- Daily Work Logs
- Progress Tracking
- Hours Logging
- Completion Percentage
- Work History

## Blocker Management

- Raise Blockers
- Severity Classification
- Escalation Tracking
- Resolution Status

## AI Intelligence

- Task Delay Prediction
- Sprint Risk Analysis
- Workload Balance Score
- Smart Task Recommendation

## Dashboard & Analytics

- Executive Dashboard
- Manager Dashboard
- Employee Dashboard
- KPI Dashboard
- Productivity Reports
- Trend Analysis

:contentReference[oaicite:2]{index=2}

---

# Technology Stack

## Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Maven

## AI Service

- Python
- FastAPI
- Pandas
- Scikit-Learn
- NumPy

## Database

- PostgreSQL / MySQL

## Tools

- Git
- GitHub
- Postman

:contentReference[oaicite:3]{index=3}

---

# System Modules

The application is divided into multiple independent modules to support collaborative development.

- Authentication & RBAC
- Employee & Team Management
- Project Management
- Sprint Management
- Task & Work Log Management
- Blocker & Escalation Management
- Activity Event Tracking
- AI Prediction Service
- Analytics & KPI Layer
- Dashboard APIs

:contentReference[oaicite:4]{index=4}

---

# User Roles

The application supports different types of users with role-based permissions.

- Administrator
- Project Manager
- Team Lead
- Developer / Employee
- Data Analyst
- Client Viewer

Each role has access only to the features required for its responsibilities, ensuring secure and controlled access throughout the platform. :contentReference[oaicite:5]{index=5}

---

# Project Workflow

The workflow begins with organizational setup where administrators create users, departments, and role mappings. Project managers then create projects and define timelines. Team leads organize sprints and assign tasks to developers.

Employees update their daily work logs, task progress, and blockers. Every activity is recorded by the system and becomes input for the AI engine. The AI service evaluates project data to predict delivery risks, workload imbalance, and sprint health. Finally, dashboards provide managers with real-time insights that support faster and better decision-making. :contentReference[oaicite:6]{index=6}

---

# Database Design

The platform uses a relational database to manage operational and analytical data.

Major entities include:

- Users
- Employees
- Projects
- Sprints
- Tasks
- Work Logs
- Blockers
- Activity Events
- AI Predictions
- Dashboard Snapshots

These tables are designed to support project tracking, reporting, audit history, and AI-based predictions. :contentReference[oaicite:7]{index=7}

---

# API Overview

The backend exposes REST APIs for all major business operations.

Core APIs include:

- Authentication
- User Management
- Project Management
- Sprint Management
- Task Management
- Work Log Management
- Blocker Management
- Dashboard APIs
- AI Prediction APIs

:contentReference[oaicite:8]{index=8}

---

# Security

TaskPulse AI follows standard enterprise security practices.

- JWT Authentication
- Role-Based Authorization
- Password Encryption
- Audit Logging
- Input Validation
- Secure Session Handling
- Access Control

:contentReference[oaicite:9]{index=9}

---

# Project Architecture

The application follows a modular architecture where the Spring Boot backend handles business operations, the Python AI service provides prediction models, and the analytics layer generates KPIs and dashboards. All services communicate through REST APIs, allowing independent development and easier scalability. The architecture shown in the project document also includes an API gateway, operational database, event stream layer, notification service, and analytics components. :contentReference[oaicite:10]{index=10}

---

# Future Scope

The platform is designed to support future enterprise modules such as:

- Attendance Management
- HRMS Integration
- Payroll Management
- Client Billing
- Mobile Application
- Enterprise Reporting
- Advanced AI Models

:contentReference[oaicite:11]{index=11}

---

# Team

- Navin – Java Backend Developer
- Selvamani – Java Backend Developer
- Arsal – Python AI Developer
- Muniyappan – Data Analyst

:contentReference[oaicite:12]{index=12} :contentReference[oaicite:13]{index=13}

---

# License

This project was developed as an enterprise workforce management solution for learning, research, and software development purposes.
