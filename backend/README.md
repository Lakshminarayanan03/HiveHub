# HiveHub Central Control System

A comprehensive backend control system for the HiveHub mobile application, designed to manage users, events, and registrations across multiple colleges and institutions.

## 🎯 System Overview

This backend serves as the **central control system** that powers the HiveHub mobile app. It's not directly visible to students but operates behind the scenes to:

- **Authenticate users** and determine their roles (Student, Organizer, Admin)
- **Control access** to different features based on user permissions
- **Manage events** across multiple colleges with approval workflows
- **Track registrations** and attendance for all events
- **Provide analytics** and insights for organizers and administrators
- **Maintain security** through comprehensive logging and monitoring

## 🏗️ Architecture

### Role-Based System
- **Students**: Browse and register for events across colleges
- **Organizers**: Create and manage events, handle registrations (requires approval)
- **Admins**: Full system oversight, user management, event approval

### Key Components
- **Authentication System**: Secure login/signup with role-based responses
- **Database Layer**: Comprehensive schema for users, events, registrations
- **Security Layer**: Password hashing, login limiting, activity logging
- **API Layer**: RESTful endpoints with proper error handling
- **Monitoring System**: Activity logs, audit trails, system statistics

## 🚀 XAMPP Setup Instructions

### 1. Prerequisites
- XAMPP installed and running
- Apache and MySQL services started

### 2. Installation
```bash
# Copy backend folder to XAMPP htdocs
Copy backend folder to: E:\HiveHub\htdocs\hivehub-backend
```

### 3. Database Setup
1. Open phpMyAdmin: `http://localhost/phpmyadmin`
2. Import the database schema: `database/schema.sql`
3. Verify tables are created in `hivehub_control` database

### 4. Test Installation
- Visit: `http://localhost/hivehub-backend/`
- Should see system information and API documentation

## 📡 API Endpoints

### Authentication
- **POST** `/auth/login.php` - User login with role-based response
- **POST** `/auth/signup.php` - User registration with approval workflow

### System Information
- **GET** `/` - API documentation and system status

## 🧪 Testing with Postman

### Base URL
```
http://localhost/hivehub-backend
```

### Test Accounts
| Email | Password | Role | Status |
|-------|----------|------|--------|
| student@hivehub.com | password123 | student | active |
| organizer@hivehub.com | password123 | organizer | active |
| admin@hivehub.com | password123 | admin | active |

### Login Example
```json
POST /auth/login.php
Content-Type: application/json

{
    "email": "student@hivehub.com",
    "password": "password123"
}
```

### Signup Example
```json
POST /auth/signup.php
Content-Type: application/json

{
    "email": "newuser@example.com",
    "password": "password123",
    "first_name": "John",
    "last_name": "Doe",
    "role": "student",
    "college_name": "Sample University",
    "department": "Computer Science",
    "year_of_study": 2,
    "phone": "9876543210"
}
```

## 📊 Role-Based Responses

### Student Login Response
```json
{
    "success": true,
    "message": "Login successful - Welcome to HiveHub Control System",
    "data": {
        "token": "...",
        "user": {
            "id": 1,
            "email": "student@hivehub.com",
            "role": "student",
            "college_name": "ABC University"
        },
        "system_info": {
            "navigation_menu": {
                "dashboard": "/student/dashboard",
                "browse_events": "/student/events",
                "my_registrations": "/student/registrations"
            },
            "role_permissions": {
                "can_view_events": true,
                "can_register_events": true,
                "can_create_events": false
            }
        }
    }
}
```

### Organizer Features
- Event creation and management
- Registration handling
- Attendance tracking
- Event analytics
- Communication tools

### Admin Capabilities
- User management across all colleges
- Event approval workflow
- System-wide analytics
- Audit logs and monitoring
- College management

## 🔒 Security Features

- **Password Security**: Bcrypt hashing with salt
- **Login Protection**: Failed attempt limiting and lockout
- **Session Management**: Secure token-based authentication
- **Input Validation**: Comprehensive sanitization and validation
- **SQL Injection Prevention**: Prepared statements throughout
- **Activity Logging**: Complete audit trail of user actions
- **Error Handling**: Secure error responses without information leakage

## 📈 Monitoring & Analytics

### System Logs
- User authentication attempts
- Event creation and modifications
- Registration activities
- Administrative actions
- System errors and warnings

### Statistics Tracking
- User counts by role and status
- Event statistics by college
- Registration trends
- System performance metrics

## 🗄️ Database Schema

### Core Tables
- **users**: Central user management with roles and status
- **events**: Event information with approval workflow
- **event_registrations**: Registration tracking and attendance
- **colleges**: Multi-college support
- **system_logs**: Comprehensive activity logging
- **system_settings**: Configuration management

### Key Features
- Foreign key relationships for data integrity
- Indexes for optimal query performance
- JSON fields for flexible data storage
- Timestamp tracking for all activities

## 🔧 Configuration

### Environment Settings
- Database connection parameters
- Security configurations (JWT secret, session timeout)
- Feature flags (approval requirements, auto-cleanup)
- System limits (max login attempts, lockout time)

### Customization
- Role permissions can be modified in auth files
- Navigation menus are role-specific and customizable
- System features can be enabled/disabled per role
- Approval workflows can be configured

## 📱 Mobile App Integration

The backend is designed to seamlessly integrate with the Android mobile app:

- **CORS enabled** for cross-origin requests
- **JSON responses** with consistent structure
- **Role-based navigation** data for UI rendering
- **Permission flags** for feature availability
- **Error handling** with user-friendly messages

## 🚨 Error Handling

- Comprehensive error logging
- User-friendly error messages
- HTTP status codes following REST standards
- Validation error details for form handling
- Security-conscious error responses

## 📝 Development Notes

- Built for XAMPP development environment
- Follows PHP best practices and security standards
- Modular architecture for easy maintenance
- Comprehensive commenting and documentation
- Ready for production deployment with minor configuration changes

## 🤝 Support

For technical support or questions about the HiveHub Control System:
- Check the API documentation at the root endpoint
- Review error logs in the logs directory
- Verify database connections and table structure
- Test with provided sample accounts

---

**HiveHub Control System** - Powering seamless event management across educational institutions.