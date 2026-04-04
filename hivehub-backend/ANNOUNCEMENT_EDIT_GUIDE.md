# Announcement Edit & Delete Guide

## Overview
Organizers can **CREATE, READ, UPDATE, and DELETE** announcements for their events.

## Quick Test
Run this to test all CRUD operations:
```
http://localhost/hivehub-backend/test-announcement-crud.php
```

## API Endpoints

### 1. CREATE Announcement
**POST** `/organizer/announcements.php`

```json
{
  "event_id": 1,
  "title": "Important Update",
  "message": "Event venue has changed",
  "target_audience": "registered",
  "priority": "high"
}
```

### 2. READ Announcements

**Get all announcements:**
```
GET /organizer/announcements.php
```

**Get announcements for specific event:**
```
GET /organizer/announcements.php?event_id=1
```

**Get single announcement details:**
```
GET /organizer/announcements.php?announcement_id=1
```

### 3. UPDATE Announcement
**PUT** `/organizer/announcements.php`

```json
{
  "announcement_id": 1,
  "title": "Updated Title",
  "message": "Updated message content",
  "priority": "urgent",
  "is_active": true
}
```

**Updatable fields:**
- `title` - Change announcement title
- `message` - Change announcement content
- `priority` - Change priority (low, normal, high, urgent)
- `is_active` - Activate/deactivate announcement

**Response:**
```json
{
  "success": true,
  "message": "Announcement updated successfully",
  "data": {
    "announcement_id": 1,
    "title": "Updated Title",
    "message": "Updated message content",
    "priority": "urgent",
    "is_active": true,
    "updated_at": "2026-02-08 21:30:00"
  }
}
```

### 4. DELETE Announcement
**DELETE** `/organizer/announcements.php?announcement_id=1`

**Response:**
```json
{
  "success": true,
  "message": "Announcement deleted successfully",
  "data": {
    "announcement_id": 1,
    "title": "Important Update",
    "event_id": 1,
    "deleted_at": "2026-02-08 21:35:00"
  }
}
```

## Security Rules

1. **Ownership Validation:**
   - Organizers can only edit/delete their own announcements
   - Attempting to edit another organizer's announcement returns 404

2. **Event Validation:**
   - Announcement must belong to an event owned by the organizer

3. **Cascade Delete:**
   - Deleting an announcement also deletes all read tracking records

## Android Integration

### Show Edit/Delete Buttons
```kotlin
// In organizer's announcement list
if (announcement.organizerId == currentUserId) {
    // Show edit and delete buttons
    btnEdit.visibility = View.VISIBLE
    btnDelete.visibility = View.VISIBLE
}
```

### Update Announcement
```kotlin
val updateRequest = UpdateAnnouncementRequest(
    announcement_id = announcementId,
    title = "Updated Title",
    message = "Updated message",
    priority = "high"
)

apiService.updateAnnouncement(token, updateRequest)
    .enqueue(object : Callback<AnnouncementResponse> {
        override fun onResponse(call: Call, response: Response) {
            if (response.isSuccessful) {
                Toast.makeText(context, "Updated", Toast.LENGTH_SHORT).show()
                refreshList()
            }
        }
    })
```

### Delete Announcement
```kotlin
// Show confirmation dialog first
AlertDialog.Builder(context)
    .setTitle("Delete Announcement")
    .setMessage("Are you sure you want to delete this announcement?")
    .setPositiveButton("Delete") { _, _ ->
        apiService.deleteAnnouncement(token, announcementId)
            .enqueue(object : Callback<DeleteResponse> {
                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
                        refreshList()
                    }
                }
            })
    }
    .setNegativeButton("Cancel", null)
    .show()
```

## Testing with cURL

### Create
```bash
curl -X POST http://localhost/hivehub-backend/organizer/announcements.php \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"event_id":1,"title":"Test","message":"Test message","priority":"normal"}'
```

### Read
```bash
curl -X GET "http://localhost/hivehub-backend/organizer/announcements.php?announcement_id=1" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Update
```bash
curl -X PUT http://localhost/hivehub-backend/organizer/announcements.php \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"announcement_id":1,"title":"Updated","priority":"high"}'
```

### Delete
```bash
curl -X DELETE "http://localhost/hivehub-backend/organizer/announcements.php?announcement_id=1" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Error Responses

### Announcement Not Found
```json
{
  "success": false,
  "message": "Announcement not found or permission denied"
}
```

### No Fields to Update
```json
{
  "success": false,
  "message": "No fields to update"
}
```

### Missing Announcement ID
```json
{
  "success": false,
  "message": "Announcement ID is required"
}
```

## Logging

All operations are logged to PHP error log:
- Update attempts with field changes
- Delete operations with announcement details
- Permission denied attempts

Check logs at: `xampp/apache/logs/error.log`

## Best Practices

1. **Always show confirmation before delete**
2. **Validate input on client side** (title not empty, etc.)
3. **Refresh list after update/delete**
4. **Show loading indicator during operations**
5. **Handle errors gracefully** (network errors, permission denied)
6. **Consider undo functionality** for accidental deletes

## Complete Flow Example

```
1. Organizer views their announcements
2. Clicks "Edit" on an announcement
3. Edit form opens with current values pre-filled
4. Organizer modifies title and priority
5. Clicks "Save"
6. App sends PUT request
7. Backend validates ownership
8. Backend updates announcement
9. App receives success response
10. App refreshes list
11. Updated announcement appears with new values
```
