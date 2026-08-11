# HiveHub

> A mobile platform for discovering, registering, and managing inter-college events through a unified ecosystem.

HiveHub is a full-stack Android application designed to solve the fragmentation of inter-college event management. Students can discover events across participating colleges, register for events, and track their activities. Organizers can create and manage events, monitor registrations, and view basic event metrics. Administrators can manage users, colleges, events, approvals, and platform-wide activity.

![HiveHub Application Screens](docs/Screenshots/hivehub-screens.png)
*Landing Page · Student Dashboard · Organizer Dashboard · Admin Dashboard*

## The Problem

Inter-college events are often fragmented across disconnected channels:

- **WhatsApp groups** with limited reach
- **Instagram pages** without structured information
- **Individual college websites** that students don't regularly check
- **Physical posters** and announcements with limited visibility
- **Other disconnected communication channels**

This fragmentation causes:
- Students missing events outside their own college
- Inefficient event discovery
- Manual and time-consuming registration processes
- Difficulty for organizers managing participants across colleges
- Lack of centralized administrative visibility
- Poor communication between organizers and attendees

## The Solution

HiveHub provides a centralized platform where:

**Students:**
- Discover events from multiple colleges
- Search and filter events by category, keyword, or date
- Register for events with validation
- Track their event registrations and history

**Organizers:**
- Create events with detailed configuration
- Manage event details and capacity
- View and manage registrations
- Monitor basic event metrics (registration counts, revenue)

**Admins:**
- Manage users and their roles
- Manage participating colleges
- Oversee all events across the platform
- Approve events through workflow
- Monitor platform-wide activity

## User Roles

| Role | Capabilities |
| --- | --- |
| **Student** | Discover, search, filter and register for events; track registrations |
| **Organizer** | Create events, manage registrations, view event metrics and manage event status |
| **Admin** | Manage users and colleges, oversee events, approve events and view system-level information |

## Key Features

### ✅ Implemented

**Authentication & Authorization**
- Role-based authentication (Student, Organizer, Admin)
- Email/password authentication with bcrypt hashing
- Role-specific dashboards and navigation
- Token-based session management

**Student Event Discovery**
- Search events by keyword (title/description)
- Filter by category (technical, cultural, sports, etc.)
- View detailed event information (venue, date, fee, capacity)
- Register for free events with validation
- Capacity and duplicate registration prevention
- My Events tracking (upcoming, past, cancelled)

**Organizer Event Management**
- Create events with comprehensive configuration
- Set event parameters (date, venue, capacity, fees)
- View and manage event registrations
- Basic analytics (registration counts, revenue metrics)
- Event approval workflow (draft → pending → approved)

**Admin Platform Management**
- User management across all colleges
- College management (add, edit, activate/deactivate)
- System-wide event oversight and approval
- Role and status management
- Platform-level analytics and KPIs

**Backend Infrastructure**
- RESTful API with 16+ endpoints
- JSON-based request/response handling
- Input validation and error handling
- Comprehensive activity logging
- MySQL database with referential integrity

### ⏳ Planned / Future

The following features are planned but **not yet implemented**:
- Student networking and connections
- Push notifications (FCM integration)
- Payment gateway integration for paid events
- Advanced analytics dashboards
- In-app messaging
- Feedback and support systems
- Production testing and deployment optimization

## Architecture

```
┌─────────────────────────────────┐
│   Android Application           │
│   Kotlin + XML + MVVM           │
│   Student / Organizer / Admin   │
└────────────┬────────────────────┘
             │ Retrofit / HTTP
             ▼
┌─────────────────────────────────┐
│   PHP REST API                  │
│   Auth / Student / Organizer    │
│   Admin / Security / Validation │
└────────────┬────────────────────┘
             │ PDO
             ▼
┌─────────────────────────────────┐
│   MySQL                         │
│   Users / Events / Registrations│
│   Colleges / Logs / Settings    │
└─────────────────────────────────┘
```

**Architecture Overview:**
- **Android** serves as the client application with role-specific interfaces
- **Retrofit/OkHttp** handle HTTP communication and API requests
- **PHP** provides the RESTful API layer with business logic
- **MySQL** stores application data with proper relationships
- Role-based modules separate student, organizer, and admin workflows

## Tech Stack

### Android
- **Kotlin** - Primary language
- **XML Layouts** - UI design
- **MVVM** - Architecture pattern
- **ViewBinding** - View access
- **RecyclerView** - Dynamic lists
- **Material Design Components** - UI components
- **ConstraintLayout** - Flexible layouts

### Networking
- **Retrofit 2.9.0** - REST client
- **OkHttp 4.12.0** - HTTP client
- **Gson** - JSON serialization
- **HttpLoggingInterceptor** - Network debugging

### Backend
- **PHP 8.0.30** - Server-side language
- **RESTful API** - API architecture
- **Apache 2.4.58** - Web server
- **XAMPP** - Development environment

### Database
- **MySQL** - Relational database
- **PDO** - Database abstraction
- **Foreign Keys** - Referential integrity
- **Indexes** - Query optimization
- **ENUM Types** - Status management
- **Timestamps** - Audit trails

### Security
- **bcrypt** - Password hashing
- **Token-based auth** - Session management
- **HMAC signing** - Token verification
- **Environment variables** - Secret management
- **Prepared statements** - SQL injection prevention
- **Role-based authorization** - Access control
- **Login attempt limiting** - Brute force protection
- **Activity logging** - Audit trails

### Development Tools
- **Android Studio** - IDE
- **Git** - Version control
- **GitHub** - Code hosting
- **Postman** - API testing
- **phpMyAdmin** - Database management
- **XAMPP** - Local development server

## Security

HiveHub implements multiple layers of security:

- **Environment-based configuration**: Secrets managed via environment variables, never committed
- **Password hashing**: bcrypt with salt for all user passwords
- **Prepared statements**: SQL injection prevention throughout
- **Role-based authorization**: Endpoint-level access control
- **HMAC token signing**: Cryptographic verification of authentication tokens
- **Login attempt limiting**: Automatic lockout after failed attempts
- **Activity logging**: Comprehensive audit trail of system actions

No credentials, tokens, or secrets are exposed in the codebase.

## My Contributions

HiveHub was developed collaboratively by a three-person team. My primary contributions include:

### Android & API Integration
- Integrated the Android application with the PHP REST API
- Configured Retrofit and OkHttp for networking
- Implemented API service interfaces and data models
- Built request/response handling and error management

### Authentication & Security
- Implemented HMAC-based token signing for secure authentication
- Configured environment-based credential management
- Contributed to authentication security improvements
- Enhanced event registration security

### Role-Based Experience
- Redesigned the login flow with role selection
- Implemented role-specific navigation patterns
- Built and refined Organizer and Admin dashboard flows
- Organized Android codebase into role-based modules (auth, student, organizer, admin)

### Engineering & Repository Practices
- Improved repository hygiene and .gitignore configuration
- Maintained Git-based collaborative development workflow
- Created comprehensive technical planning documentation
- Implemented security best practices throughout

## Project Scale

- **40+ Android screens/activities** across three user roles
- **16+ REST API endpoints** organized by role
- **6 core database tables** with relationships
- **3 user roles** with distinct capabilities
- **3-person development team** with collaborative workflow
- **Multi-college architecture** supporting multiple institutions

## Database

The MySQL database consists of six core tables:

- **users** - User accounts with roles and authentication
- **events** - Event details, configuration, and status
- **event_registrations** - Student registrations and attendance
- **colleges** - Participating institutions
- **system_logs** - Activity audit trail
- **system_settings** - Platform configuration

Database features:
- Foreign key relationships for referential integrity
- Indexes for optimized query performance
- ENUM types for status management
- Automatic timestamps for audit trails
- Cascade delete relationships where appropriate

## Project Structure

```
app/
├── auth/                    # Authentication screens
├── student/                 # Student module
├── organizer/               # Organizer module
├── admin/                   # Admin module
├── api/                     # Retrofit API configuration
├── models/                  # Data models
├── adapters/                # RecyclerView adapters
└── utils/                   # Utility classes

backend/
├── auth/                    # Authentication endpoints
├── student/                 # Student API endpoints
├── organizer/               # Organizer API endpoints
├── admin/                   # Admin API endpoints
├── config/                  # Configuration files
├── database/                # Database schema
└── utils/                   # Backend utilities
```

## Getting Started

### Prerequisites

- Android Studio
- Android SDK (API 24+)
- JDK 8+
- XAMPP (Apache + MySQL)
- PHP 8.0+
- MySQL
- Git

### Installation

1. **Clone the repository:**
```bash
git clone https://github.com/Lakshminarayanan03/HiveHub.git
cd HiveHub
```

2. **Backend Setup:**
   - Copy the `backend/` directory to your XAMPP `htdocs` folder
   - Start Apache and MySQL services in XAMPP
   - Create MySQL database using `backend/database/schema.sql`
   - Configure environment variables in `backend/.env`

3. **Android Setup:**
   - Open the project in Android Studio
   - Configure API base URL in `app/src/main/java/com/example/hivehub/api/RetrofitClient.kt`
   - For emulator: use `http://10.0.2.2/hivehub-backend/`
   - For physical device: use your computer's IP address
   - Sync Gradle and build the project

4. **Run the application:**
   - Build and run on an Android emulator or physical device
   - Use test accounts from the database schema to login

## Current Status

### ✅ Completed

- Project setup and architecture
- Authentication and authorization
- Role-based access control
- Student event discovery and search
- Event registration (free events)
- Organizer event management
- Admin user and college management
- Multi-college support architecture
- REST API integration
- MySQL database integration
- Security implementation
- Activity logging

### ⏳ Planned

- Student networking features
- Push notifications
- Payment gateway integration
- Additional utilities
- Expanded analytics
- Comprehensive testing
- Production deployment optimization

**The current implementation supports the core event discovery, registration, event management, and administrative workflows.**

## Roadmap

| Phase | Status |
|-------|--------|
| **Phase 1** — Setup & Authentication | ✅ Completed |
| **Phase 2** — Core Events (Student + Organizer) | ✅ Completed |
| **Phase 3** — Admin & Multi-College | ✅ Completed |
| **Phase 4** — Networking & Notifications | ⏳ Planned |
| **Phase 5** — Payments & Utilities | ⏳ Planned |
| **Phase 6** — Testing & Polish | ⏳ Planned |

## Team

HiveHub was developed collaboratively by a three-person team as a final-year project, combining Android development, backend API design, and database architecture.

## License

This project is part of academic coursework and portfolio presentation.

---

**HiveHub** - Connecting colleges through unified event management.
