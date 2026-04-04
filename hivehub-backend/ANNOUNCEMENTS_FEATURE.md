# Announcements Feature

## Overview
Organizers can send announcements/messages to participants of their events. Students receive these announcements and can mark them as read.

## Setup Instructions

### 1. Run Database Migration
Execute the SQL file to create the announcements tables:

```sql
-- Open phpMyAdmin: http://localhost/phpmyadmin
-- Select database: hivehub_control
-- Run: hivehub-backend/database/add-announcements.sql
```

This creates:
- `announcements` table - Stores all announcements
- `announcement_reads` table - Tracks which students have read which announcements

### 2. Test the Feature
Run the test script:
```
http://localhost/hivehub-backend/test-announcements.php
```

## API Endpoints

### Organizer Endpoints

#### 1. Create Announcement
**POST** `/organizer/announcements.php`

**Request:**
```json
{
  "event_id": 1,
  "title": "Important Update",
  "message": "The venue has been changed to Building A, Room 101.",
  "target_audience": "registered",
  "priority": "high"
}
```

**Fields:**
- `event_id` (required) - Event to send announcement for
- `title` (required) - Announcement title
- `message` (required) - Announcement message
- `target_audience` (optional) - "all", "registered", "waitlisted" (default: "registered")
- `priority` (optional) - "low", "normal", "high", "urgent" (default: "normal")

**Response:**
```json
{
  "success": true,
  "message": "Announcement created successfully",
  "data": {
    "announcement_id": 1,
    "event_id": 1,
    "event_title": "Tech Conference 2026",
    "title": "Important Update",
    "message": "The venue has been changed...",
    "target_audience": "registered",
    "priority": "high",
    "total_recipients": 25,
    "created_at": "2026-02-08 21:00:00"
  }
}
```

#### 2. List All Announcements
**GET** `/organizer/announcements.php`

Returns all announcements for all organizer's events.

#### 3. List Announcements for Event
**GET** `/organizer/announcements.php?event_id=1`

Returns announcements for a specific event.

#### 4. Get Announcement Details
**GET** `/organizer/announcements.php?announcement_id=1`

**Response:**
```json
{
  "success": true,
  "data": {
    "announcement_id": 1,
    "event_id": 1,
    "event_title": "Tech Conference 2026",
    "title": "Important Update",
    "message": "The venue has been changed...",
    "target_audience": "registered",
    "priority": "high",
    "total_recipients": 25,
    "read_count": 15,
    "read_percentage": 60.0,
    "created_at": "2026-02-08 21:00:00",
    "sent_at": "2026-02-08 21:00:00"
  }
}
```

#### 5. Update Announcement
**PUT** `/organizer/announcements.php`

**Request:**
```json
{
  "announcement_id": 1,
  "title": "Updated Title",
  "message": "Updated message",
  "priority": "urgent",
  "is_active": true
}
```

#### 6. Delete Announcement
**DELETE** `/organizer/announcements.php?announcement_id=1`

### Student Endpoints

#### 1. View All Announcements
**GET** `/student/announcements.php`

Returns all announcements for events the student is registered for.

**Response:**
```json
{
  "success": true,
  "data": {
    "announcements": [
      {
        "announcement_id": 1,
        "event_id": 1,
        "event_title": "Tech Conference 2026",
        "event_date": "2026-03-15 10:00:00",
        "title": "Important Update",
        "message": "The venue has been changed...",
        "priority": "high",
        "organizer_name": "Jane Organizer",
        "is_read": false,
        "read_at": null,
        "created_at": "2026-02-08 21:00:00",
        "time_ago": "2 hours ago"
      }
    ],
    "total_announcements": 5,
    "unread_count": 2
  }
}
```

#### 2. View Announcements for Event
**GET** `/student/announcements.php?event_id=1`

Returns announcements for a specific event.

#### 3. Mark Announcement as Read
**POST** `/student/announcements.php`

**Request:**
```json
{
  "announcement_id": 1
}
```

**Response:**
```json
{
  "success": true,
  "message": "Announcement marked as read",
  "data": {
    "announcement_id": 1,
    "marked_read": true
  }
}
```

## Database Schema

### announcements Table
```sql
- id (INT, PRIMARY KEY)
- event_id (INT, FOREIGN KEY)
- organizer_id (INT, FOREIGN KEY)
- title (VARCHAR 255)
- message (TEXT)
- target_audience (ENUM: all, registered, waitlisted)
- priority (ENUM: low, normal, high, urgent)
- is_active (BOOLEAN)
- total_recipients (INT)
- read_count (INT)
- created_at (TIMESTAMP)
- sent_at (TIMESTAMP)
```

### announcement_reads Table
```sql
- id (INT, PRIMARY KEY)
- announcement_id (INT, FOREIGN KEY)
- user_id (INT, FOREIGN KEY)
- read_at (TIMESTAMP)
- UNIQUE(announcement_id, user_id)
```

## Features

### For Organizers
- ✅ Create announcements for their events
- ✅ Target specific audiences (all, registered, waitlisted)
- ✅ Set priority levels (low, normal, high, urgent)
- ✅ View read statistics (how many recipients read the announcement)
- ✅ Update announcements
- ✅ Delete announcements
- ✅ View all announcements across all their events

### For Students
- ✅ View announcements for registered events only
- ✅ See unread count
- ✅ Mark announcements as read
- ✅ See time ago (e.g., "2 hours ago")
- ✅ Filter by event
- ✅ See organizer name

## Business Rules

1. **Access Control:**
   - Organizers can only create/edit/delete announcements for their own events
   - Students can only view announcements for events they're registered for

2. **Target Audience:**
   - "all" - All participants (registered + waitlisted)
   - "registered" - Only confirmed registrations
   - "waitlisted" - Only waitlisted participants

3. **Read Tracking:**
   - Each student can mark an announcement as read only once
   - Read count is automatically updated
   - Read percentage is calculated: (read_count / total_recipients) * 100

4. **Priority Levels:**
   - urgent - Critical updates (red badge in UI)
   - high - Important updates (orange badge)
   - normal - Regular updates (blue badge)
   - low - Optional information (gray badge)

## Android Integration

### Display Announcements List
```kotlin
// In student app - show badge with unread count
// In organizer app - show read statistics
```

### Push Notifications (Future Enhancement)
- Send push notification when new announcement is created
- Use Firebase Cloud Messaging (FCM)
- Include announcement title and priority

## Security

- ✅ Token-based authentication
- ✅ Role-based access control (organizer/student)
- ✅ Ownership validation (organizers can only manage their announcements)
- ✅ Registration validation (students can only view announcements for their events)
- ✅ SQL injection prevention (prepared statements)
- ✅ Input sanitization

## Future Enhancements

1. **Scheduled Announcements** - Send at specific time
2. **Rich Text** - Support formatting, links, images
3. **Push Notifications** - Real-time alerts
4. **Email Notifications** - Send via email too
5. **Announcement Templates** - Pre-defined messages
6. **Bulk Actions** - Send to multiple events at once
7. **Analytics** - Track engagement metrics
8. **Reply Feature** - Allow students to respond

## Testing Checklist

- [ ] Run database migration
- [ ] Create announcement as organizer
- [ ] View announcements as organizer
- [ ] Update announcement
- [ ] Delete announcement
- [ ] View announcements as student
- [ ] Mark announcement as read
- [ ] Verify read statistics update
- [ ] Test access control (student can't create, organizer can't see other's announcements)
