# PulsePoll — Internal Polling Management System

React + Vite frontend for the FSD-13 Internal Polling Management System.

## Features
- Registration and login
- JWT-based API authentication
- USER and ADMIN route separation
- Active poll listing and voting
- Admin poll creation and activation/deactivation
- Dynamic results view
- Responsive desktop and mobile layout

## Requirements
- Node.js 18+
- Running Spring Boot backend
- MongoDB Atlas configured by the backend

## Run locally
```bash
npm install
cp .env.example .env
npm run dev
```

Set `VITE_API_BASE_URL` in `.env` to your backend API base URL, for example:
`VITE_API_BASE_URL=http://localhost:8080/api`

## Build
```bash
npm run build
npm run preview
```

## Expected API contract
The frontend expects the backend endpoints below:
- `POST /auth/register` — `{ username, email, password }`
- `POST /auth/login` — returns `{ token, user }` (or `{ accessToken, ... }`)
- `GET /auth/me`
- `GET /polls/active`
- `GET /polls`
- `GET /polls/{id}`
- `POST /polls`
- `PATCH /polls/{id}/status`
- `POST /polls/{id}/vote` — `{ selectedOption }`
- `GET /polls/{id}/my-vote`
- `GET /polls/{id}/results`

Adjust `src/pages` if your backend uses different JSON property names or endpoint paths. The backend must enforce authorization and the one-vote-per-user-per-poll rule; frontend controls are not a security boundary.

## Deployment
Deploy this folder as a Vercel project. Set the Vercel root directory to `frontend` (or the folder containing this package.json), build command to `npm run build`, and output directory to `dist`. Configure `VITE_API_BASE_URL` to the deployed backend API URL.

Configure backend CORS to allow the deployed frontend origin.
