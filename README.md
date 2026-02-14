Chat Storage API Documentation
Overview

The Chat Storage API provides endpoints to manage chat sessions and messages. It supports creating, renaming, favoriting, and deleting chat sessions, as well as adding and retrieving messages. The API is designed with rate limiting and user authentication using API keys.

Authentication

All endpoints require authentication via an API Key.

Authentication Header: X-API-KEY
Example:

X-API-KEY: your_api_key

Base URL
http://localhost:8080/v1

End Points


1.Create a New Chat Session
POST /v1/sessions

Description: Creates a new chat session with a user ID and session name.

Request:

{
  "userId": "user123",
  "name": "Test Session"
}


Response:

{
  "sessionId": "UUID",
  "name": "Test Session",
  "sessionCode": "SN1",
  "isActive": true,
  "createdAt": "2022-12-01T10:00:00"
}


Status Codes:

200 OK: Session created successfully

400 Bad Request: Invalid input

429 Too Many Requests: Rate limit exceeded

2.Rename a Chat Session
PATCH /v1/sessions/{id}/rename

Description: Renames an existing chat session by its ID.

Request:

{
  "name": "Updated Session"
}


Response:

{
  "sessionId": "UUID",
  "name": "Updated Session",
  "sessionCode": "SN1",
  "isActive": true,
  "createdAt": "2022-12-01T10:00:00"
}


Status Codes:

200 OK: Session renamed successfully

401 Unauthorized: No valid authentication

404 Not Found: Session not found

429 Too Many Requests: Rate limit exceeded

3.Mark a Chat Session as Favorite
PATCH /v1/sessions/{id}/favorite

Description: Marks or unmarks a chat session as a favorite.

Request Parameters:

fav: Boolean (true to mark as favorite, false to unmark)

Response:

{
  "sessionId": "UUID",
  "name": "Test Session",
  "sessionCode": "SN1",
  "isActive": true,
  "isFavorite": true,
  "createdAt": "2022-12-01T10:00:00"
}


Status Codes:

200 OK: Successfully marked/unmarked as favorite

404 Not Found: Session not found

429 Too Many Requests: Rate limit exceeded

4.Delete a Chat Session
DELETE /v1/sessions/{id}

Description: Deletes an existing chat session by its ID.

Response: No content on successful deletion.

Status Codes:

204 No Content: Session deleted successfully

401 Unauthorized: No valid authentication

404 Not Found: Session not found

5.Add a New Message to a Session
POST /v1/messages

Description: Adds a new message to an existing session.

Request:

{
"sessionId": "3c7dd117-9088-432a-8bfa-5a53c1d427e1",
"sender": "USER",
"messageContent": "This is a message",
"retrievedContext": "Test data"
}


Response:

{

  "id": "a8d9d2ab-bd1f-4b52-92df-29cc07b61f82",
  "messageId": "UUID",
  "messageContent": "This is a message",
  "sender": "USER"
  "timestamp": "2022-12-01T10:05:00"
}


Status Codes:

200 OK: Message added successfully

400 Bad Request: Invalid input

401 Unauthorized: No valid authentication

429 Too Many Requests: Rate limit exceeded

6.Get Messages for a Session
GET /v1/messages/{sessionId}

Description: Retrieves all messages for a specific session, supporting pagination.

Request Parameters:

page: Page number (default: 0)

size: Number of messages per page (default: 10)

Response:

{
  "content": [
    {
      "messageId": "UUID",
      "messageContent": "This is a message",
      "sender": "user123",
      "timestamp": "2022-12-01T10:05:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 1,
  "totalPages": 1
}


Status Codes:

200 OK: Messages retrieved successfully

401 Unauthorized: No valid authentication

404 Not Found: Session not found

429 Too Many Requests: Rate limit exceeded

Rate Limiting

Rate limit: Users are allowed a specific number of requests per minute. If the rate limit is exceeded, the API will respond with:

429 Too Many Requests status, with a message: "Rate limit exceeded. Try again later."

Error Handling

All error responses follow a standard format:

Response Format:

{
  "message": "Error description",
  "errors": ["List of errors"]
}


Common Errors:

400 Bad Request: Invalid input data or missing required fields.

401 Unauthorized: No API key or invalid API key provided.

404 Not Found: Resource (e.g., session or message) not found.

429 Too Many Requests: Rate limit exceeded.

500 Internal Server Error: Unexpected error on the server side.

Swagger API Docs

The API is documented with Swagger. You can view the API documentation by visiting:

http://localhost:8080/swagger-ui.html

Setup and Installation

Clone the repository:

git clone https://your-repository-url


Install dependencies:

mvn install


Run the application:

mvn spring-boot:run


Access the API documentation at:

http://localhost:8080/swagger-ui.html

Open api doc :http://localhost:8080/v3/api-docs
/api-doc/api-doc.yaml

Sample postman collection under:
/resources/chat-storage.postman_collection