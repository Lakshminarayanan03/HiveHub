# HiveHub Backend - E: Drive XAMPP Setup Guide

## 📁 Your XAMPP Location
- **XAMPP Root**: `E:\HiveHub\`
- **Backend Location**: `E:\HiveHub\htdocs\hivehub-backend\`
- **Access URL**: `http://localhost/hivehub-backend/`

## 🚀 Quick Setup Steps

### 1. Copy Files
```
Copy the entire 'backend' folder contents to:
E:\HiveHub\htdocs\hivehub-backend\
```

### 2. Start XAMPP Services
- Open XAMPP Control Panel
- Start **Apache** service
- Start **MySQL** service

### 3. Setup Database
1. Open browser and go to: `http://localhost/phpmyadmin`
2. Click "Import" tab
3. Choose file: `E:\HiveHub\htdocs\hivehub-backend\database\schema.sql`
4. Click "Go" to import
5. Verify `hivehub_control` database is created with tables

### 4. Test Installation
1. Open browser and go to: `http://localhost/hivehub-backend/`
2. You should see the HiveHub Control System API information page
3. Check that system status shows "operational"

## 🧪 Test with Postman

### Login Test
- **URL**: `http://localhost/hivehub-backend/auth/login.php`
- **Method**: POST
- **Headers**: `Content-Type: application/json`
- **Body**:
```json
{
    "email": "student@hivehub.com",
    "password": "password123"
}
```

### Signup Test
- **URL**: `http://localhost/hivehub-backend/auth/signup.php`
- **Method**: POST
- **Headers**: `Content-Type: application/json`
- **Body**:
```json
{
    "email": "test@example.com",
    "password": "password123",
    "first_name": "Test",
    "last_name": "User",
    "role": "student",
    "college_name": "Test University",
    "department": "Computer Science"
}
```

## 🔧 File Structure Check
Your E: drive should look like this:
```
E:\HiveHub\
├── htdocs\
│   └── hivehub-backend\
│       ├── auth\
│       │   ├── login.php
│       │   └── signup.php
│       ├── config\
│       │   ├── config.php
│       │   └── database.php
│       ├── database\
│       │   └── schema.sql
│       ├── utils\
│       │   ├── Response.php
│       │   └── Security.php
│       ├── logs\ (auto-created)
│       ├── .htaccess
│       ├── index.php
│       └── README.md
```

## ✅ Verification Checklist

- [ ] XAMPP Apache service is running
- [ ] XAMPP MySQL service is running
- [ ] Database `hivehub_control` exists in phpMyAdmin
- [ ] All tables are created (users, events, colleges, etc.)
- [ ] `http://localhost/hivehub-backend/` shows API info
- [ ] Login test with student@hivehub.com works
- [ ] Signup test creates new user successfully

## 🚨 Troubleshooting

### If API doesn't load:
1. Check Apache is running in XAMPP
2. Verify files are in correct location: `E:\HiveHub\htdocs\hivehub-backend\`
3. Check for PHP errors in XAMPP logs

### If database connection fails:
1. Ensure MySQL is running in XAMPP
2. Check database exists in phpMyAdmin
3. Verify database name is `hivehub_control`

### If login fails:
1. Check database has test users
2. Verify password is `password123` for test accounts
3. Check error logs in `logs/` folder

## 📞 Test Accounts
| Email | Password | Role |
|-------|----------|------|
| student@hivehub.com | password123 | student |
| organizer@hivehub.com | password123 | organizer |
| admin@hivehub.com | password123 | admin |

---
**Ready to test!** Your HiveHub Control System is configured for E: drive XAMPP setup.