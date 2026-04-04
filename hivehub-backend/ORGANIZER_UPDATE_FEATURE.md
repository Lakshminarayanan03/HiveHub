# Organizer Event Update Feature

## Overview
Organizers can now edit events that they have created. This feature allows organizers to update event details while maintaining proper access control and status validation.

## API Endpoints

### 1. Get Organizer's Events
**Endpoint:** `GET /organizer/my-events.php`

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "message": "My events retrieved successfully",
  "data": {
    "events": [
      {
        "event_id": 1,
        "title": "Tech Conference 2026",
        "description": "Annual technology conference...",
        "date": "2026-03-15 10:00:00",
        "formatted_date": "Mar 15, 2026 10:00 AM",
        "venue": "Main Auditorium",
        "category": "technical",
        "event_type": "seminar",
        "fee": 75.00,
        "max_participants": 200,
        "current_participants": 0,
        "total_registrations": 0,
        "status": "pending",
        "can_edit": true,
        "can_delete": true,
        "is_past": false
      }
    ],
    "total_events": 5,
    "status_breakdown": {
      "draft": 1,
      "pending": 2,
      "approved": 1,
      "rejected": 1,
      "cancelled": 0,
      "completed": 0
    },
    "editable_events": 4
  }
}
```

### 2. Get Event Details for Editing
**Endpoint:** `GET /organizer/event-details.php?event_id={id}`

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "message": "Event details retrieved successfully",
  "data": {
    "event_id": 1,
    "title": "Tech Conference 2026",
    "description": "Annual technology conference...",
    "category": "technical",
    "event_type": "seminar",
    "location": "Main Auditorium",
    "venue_details": "Room 101, Building A",
    "fee": 75.00,
    "event_date": "2026-03-15 10:00:00",
    "formatted_date": "Mar 15, 2026 10:00 AM",
    "end_date": "2026-03-15 18:00:00",
    "registration_start": "2026-02-01 00:00:00",
    "registration_deadline": "2026-03-14 23:59:59",
    "max_participants": 200,
    "current_participants": 0,
    "total_registrations": 0,
    "status": "pending",
    "approval_notes": null,
    "can_edit": true,
    "can_delete": true
  }
}
```

### 3. Update Event
**Endpoint:** `PUT /organizer/save-event.php`

**Headers:**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "event_id": 1,
  "title": "Updated Tech Conference 2026",
  "description": "Updated description...",
  "event_date": "2026-03-15 10:00:00",
  "venue": "Updated Venue",
  "category": "technical",
  "event_type": "seminar",
  "fee": 100.00,
  "max_participants": 250,
  "venue_details": "Updated venue details",
  "end_date": "2026-03-15 18:00:00",
  "registration_start": "2026-02-01 00:00:00",
  "registration_deadline": "2026-03-14 23:59:59"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Event updated successfully",
  "data": {
    "event_id": 1,
    "title": "Updated Tech Conference 2026",
    "description": "Updated description...",
    "event_date": "2026-03-15 10:00:00",
    "venue": "Updated Venue",
    "category": "technical",
    "event_type": "seminar",
    "fee": 100.00,
    "max_participants": 250,
    "status": "pending",
    "updated_at": "2026-02-08 20:45:00"
  }
}
```

## Business Rules

### Edit Permissions
Organizers can only edit events that:
1. **Belong to them** - They must be the creator of the event
2. **Have editable status** - Only events with the following statuses can be edited:
   - `draft` - Event is still being created
   - `pending` - Event is awaiting admin approval
   - `rejected` - Event was rejected by admin

### Status Changes on Update
- If a **rejected** event is updated, its status automatically changes back to **pending** for re-approval
- Approval notes are cleared when a rejected event is updated

### Non-Editable Events
Events with the following statuses **cannot** be edited:
- `approved` - Event has been approved by admin
- `cancelled` - Event has been cancelled
- `completed` - Event has already taken place

## Validation Rules

### Required Fields for Update
- `event_id` - Must be provided and must belong to the organizer

### Optional Fields (can be updated)
- `title` - Event title
- `description` - Event description
- `event_date` - Event start date/time (format: YYYY-MM-DD HH:MM:SS)
- `end_date` - Event end date/time
- `venue` (maps to `location` in DB) - Event location
- `venue_details` - Additional venue information
- `category` - Event category
- `event_type` - Type of event (fest, workshop, seminar, etc.)
- `fee` - Registration fee
- `max_participants` - Maximum number of participants
- `registration_start` - Registration opening date/time
- `registration_deadline` - Registration closing date/time

### Date Validation
- All date fields must be in format: `YYYY-MM-DD HH:MM:SS`
- Invalid date formats will return a 400 error

## Error Responses

### Event Not Found
```json
{
  "success": false,
  "message": "Event not found or you do not have permission to update this event",
  "timestamp": "2026-02-08 20:45:00",
  "system": "HiveHub Control System",
  "version": "1.0.0"
}
```

### Cannot Edit Approved Event
```json
{
  "success": false,
  "message": "Cannot edit event with status 'approved'. Only draft, pending, or rejected events can be edited.",
  "timestamp": "2026-02-08 20:45:00",
  "system": "HiveHub Control System",
  "version": "1.0.0"
}
```

### Invalid Date Format
```json
{
  "success": false,
  "message": "Invalid event_date format. Use YYYY-MM-DD HH:MM:SS",
  "timestamp": "2026-02-08 20:45:00",
  "system": "HiveHub Control System",
  "version": "1.0.0"
}
```

## Testing

Run the test script to verify the feature:
```bash
http://localhost/hivehub-backend/test-organizer-update.php
```

This will:
1. Login as an organizer
2. Fetch the organizer's events
3. Get details of an event for editing
4. Update the event (if editable)
5. Display results and available endpoints

## Security Features

1. **Token-based authentication** - All requests require a valid Bearer token
2. **Organizer verification** - Only active organizers can access these endpoints
3. **Ownership validation** - Organizers can only edit their own events
4. **Status-based access control** - Only editable statuses can be modified
5. **Input sanitization** - All inputs are sanitized and validated
6. **SQL injection prevention** - Prepared statements are used throughout

## Logging

The system logs all update attempts with:
- Event ID being updated
- Organizer ID making the request
- Current event status
- Update fields being modified
- Success/failure status

Check logs at: `xampp/apache/logs/error.log`

## Integration with Android App

The Android app should:
1. Display an "Edit" button only for events where `can_edit: true`
2. Fetch event details using the event-details endpoint
3. Pre-populate the edit form with current values
4. Send PUT request with updated fields
5. Handle success/error responses appropriately
6. Refresh the event list after successful update

## Future Enhancements

Potential improvements:
- Allow editing of approved events with re-approval workflow
- Track edit history/audit trail
- Notify admin when rejected events are resubmitted
- Add bulk update capabilities
- Support partial updates (PATCH method)
