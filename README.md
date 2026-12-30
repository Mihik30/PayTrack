# PayTrack

PayTrack is a digital wallet app with a Vue frontend and a Spring Boot API.

## Features

- User registration, login, and account details
- Wallet top-ups and payments
- Bank, category, and merchant management
- Transfers and transaction history
- Bill splitting
- Wallet and spending analytics

## Tech stack

- Frontend: Vue 3, TypeScript, Vite, Pinia, and PrimeVue
- Backend: Spring Boot, Java 27, Spring Data JPA, and MySQL

## Run locally

### Backend

1. Create a MySQL database named `mini_project`.
2. Set the database URL, username, and password in `digital_wallet/src/main/resources/application.properties`.
3. Start the API from the project root:

   ```powershell
   cd digital_wallet
   .\mvnw.cmd spring-boot:run
   ```

The API listens on `http://localhost:8080`.

### Frontend

In another terminal, from the project root:

```powershell
cd frontend
npm install
npm run dev
```

Vite proxies `/api` requests to the backend on port 8080.

## Postman collection

Import [`mini_project.postman_collection.json`](mini_project.postman_collection.json) into Postman to load the API requests.
