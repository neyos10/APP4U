# Node/Express Backend for APP4U

Lightweight Express + SQLite backend that mirrors the endpoints expected by the Android client (`http://10.0.2.2:8000/api/` when using the emulator).

## Features
- JWT-based auth (`Bearer <token>`)
- SQLite storage (automatic bootstrapping)
- Image uploads for BAC and CIN using Multer (stored under `uploads/documents`)
- Application status endpoint compatible with the mobile Dashboard

## Endpoints (all prefixed with `/api`)
- `POST /register` — body: `name`, `email`, `password`; returns `{ success, message, token, user }`
- `POST /login` — body: `email`, `password`; returns `{ success, message, token, user }`
- `POST /logout` — stateless logout acknowledgement
- `POST /upload-bac` — multipart field `bac_document`, auth required
- `POST /upload-cin` — multipart field `cin_document`, auth required
- `GET /application-status` — auth required; returns `{ status, message, updated_at }`

## Quick start
```bash
cd backend-node
npm install
npm run dev   # or: npm start
```

The API listens on `http://localhost:8000/api`. On Android emulator use `http://10.0.2.2:8000/api/`.

## Configuration
- `PORT` (default `8000`)
- `JWT_SECRET` (default `dev_secret_key`)
You can create a `.env` file in `backend-node/` to override these.

## Data storage
- SQLite DB at `backend-node/data/app.db` (auto-created)
- Uploaded images under `backend-node/uploads/documents`

## Notes
- Passwords are hashed with bcrypt.
- Uploads are limited to 5MB and must be images.
- Application status is derived from uploaded docs and stored per user. Registering sets status to "Dossier soumis". Uploading one document sets "Dossier reçu". Uploading both sets "En cours de vérification".



