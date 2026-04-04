# HiveHub Dialogflow Chatbot Integration

## Setup Steps

### 1. Import Database Table
Import `database/add-chatbot.sql` to phpMyAdmin to create the `chatbot_logs` table.

### 2. Configure Dialogflow Credentials
Update `.env` file with your Dialogflow credentials:

```env
DIALOGFLOW_PROJECT_ID=hivehubchatbot-rtwf
DIALOGFLOW_CREDENTIALS_PATH=hivehubchatbot-rtwf-1751cf6b4be9.json
```

**How to get credentials:**
1. Go to Dialogflow Console: https://dialogflow.cloud.google.com/
2. Select your agent/project
3. Copy the Project ID
4. For Service Account JSON:
   - Go to Google Cloud Console
   - IAM & Admin → Service Accounts
   - Create or select service account
   - Create Key → JSON format
   - Download and place in `hivehub-backend` folder
   - Update DIALOGFLOW_CREDENTIALS_PATH with filename

**Note:** The access token is generated dynamically from the JSON file (expires every hour automatically).

### 3. Test the Integration
Run `test-chatbot.php` in browser to verify setup.

## API Endpoint

**URL:** `POST /chatbot/query.php`

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
    "query": "What events are happening this week?",
    "session_id": "optional_session_id"
}
```

**Response:**
```json
{
    "success": true,
    "message": "Chatbot response generated",
    "data": {
        "query": "What events are happening this week?",
        "response": "Here are the upcoming events...",
        "intent": "event.list",
        "confidence": 95.5,
        "session_id": "session_2",
        "timestamp": "2026-02-27 10:30:00"
    }
}
```

## Features

- Secure authentication (requires user token)
- Conversation logging to database
- Intent detection and confidence scoring
- Session management for context
- User context passed to Dialogflow (user_id, role, name)

## Testing with Postman

1. Login first to get token
2. Use token in Authorization header
3. Send POST request to `chatbot/query.php`
4. Check response and verify logs in database

## Database Schema

The `chatbot_logs` table stores:
- user_id (who asked)
- user_query (what they asked)
- bot_response (chatbot reply)
- intent (detected intent)
- confidence (0-100%)
- created_at (timestamp)

## Android Integration

Add this to your ApiService.kt:

```kotlin
@POST("chatbot/query.php")
suspend fun queryChatbot(
    @Body request: ChatbotRequest
): Response<ChatbotResponse>

data class ChatbotRequest(
    val query: String,
    val session_id: String? = null
)

data class ChatbotResponse(
    val success: Boolean,
    val message: String,
    val data: ChatbotData
)

data class ChatbotData(
    val query: String,
    val response: String,
    val intent: String,
    val confidence: Double,
    val session_id: String,
    val timestamp: String
)
```
