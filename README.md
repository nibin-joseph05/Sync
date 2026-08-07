# Sync — Real-Time Direct Messaging Application

A full-stack real-time 1-on-1 messaging application built with Spring Boot and Next.js. Users can register, log in, and exchange private messages in real time using WebSocket/STOMP with JWT authentication.

---

## Requirements

- Java 21
- Maven 3.9+
- Node.js 18+ and npm
- PostgreSQL 15+

---

## Project Structure

```
sync/
  backend/   Spring Boot REST API + WebSocket server
  frontend/  Next.js client application
```

---

## Backend Setup

### 1. Configure the database

Create a PostgreSQL database:

```sql
CREATE DATABASE sync_db;
```

### 2. Set environment variables

Create a `.env` file in the `backend/` directory (refer to `.env.example`):

```
DB_URL=jdbc:postgresql://localhost:5432/sync_db
DB_USERNAME=your_postgres_username
DB_PASSWORD=your_postgres_password
JWT_SECRET=your_secret_key_minimum_32_characters
JWT_EXPIRY=86400000
```

### 3. Run the backend

```bash
cd backend
./mvnw spring-boot:run
```

The backend starts on `http://localhost:8080`.

Database tables are created automatically via Hibernate on first run.

---

## Frontend Setup

### 1. Install dependencies

```bash
cd frontend
npm install
```

### 2. Configure environment

Create a `.env.local` file in the `frontend/` directory:

```
NEXT_PUBLIC_API_URL=/api
NEXT_PUBLIC_WS_URL=http://localhost:8080/ws
```

The `NEXT_PUBLIC_API_URL=/api` value routes REST calls through Next.js's built-in proxy to avoid CORS issues. The WebSocket URL connects directly to the Spring Boot server since the backend allows all origins.

### 3. Run the frontend

```bash
npm run dev
```

The frontend starts on `http://localhost:3000`.

---

## Running Both Servers

Start the backend first, then the frontend. Open `http://localhost:3000` in your browser.

To test real-time features, open two browser tabs logged into two different accounts. Messages, typing indicators, and unread badge updates all work in real time.

---

## REST API Reference

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | /api/auth/register | Register a new account | No |
| POST | /api/auth/login | Log in and receive JWT | No |
| GET | /api/users | List all users with unread counts | Yes |
| GET | /api/messages/{otherUserId} | Fetch conversation history | Yes |
| PATCH | /api/messages/{otherUserId}/read | Mark messages as read | Yes |

All authenticated endpoints require the header: `Authorization: Bearer <token>`

---

## WebSocket Reference

Connect to: `http://localhost:8080/ws` (SockJS)

Send the JWT in the STOMP CONNECT header:
```
Authorization: Bearer <token>
```

| Destination (client sends) | Description |
|---|---|
| /app/chat.send | Send a private message |
| /app/chat.typing | Broadcast typing status |

| Subscription (client receives) | Description |
|---|---|
| /user/queue/messages | Incoming private messages |
| /user/queue/typing | Incoming typing status |

---

## Features

- User registration and login with JWT authentication
- Password hashing with BCrypt
- Persistent message history stored in PostgreSQL
- Real-time private messaging over WebSocket/STOMP
- Live typing indicators
- Unread message badge counts, updated in real time
- Toast notifications for messages from background conversations
- Messages marked as read when a conversation is opened
- Auto-scroll to the latest message
