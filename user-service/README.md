# user-service
- Stores users with BCrypt-hashed passwords and their roles
- Verifies credentials for flowdesk-ui at login (`POST /api/v1/auth/verify`)
- Users are provisioned by an administrator – no self-registration
- Never called by other backend services – roles travel in the JWT
- Exposes REST API v1 on port 8084
