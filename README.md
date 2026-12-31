# Library Management API

[![Tests](https://github.com/jessed555/Library_Management/actions/workflows/tests.yml/badge.svg)](https://github.com/jessed555/Library_Management/actions/workflows/tests.yml)

A REST API for a library, built with Spring Boot. Users can create an account, search for books, and borrow and return them. Admins manage the books and users.

![The Swagger page listing the API's endpoints](docs/swagger.png)

## Features

- **Accounts:** register, log in with a JWT, and update your own profile
- **Roles:** normal users can borrow books, and admins can also manage books and users
- **Books:** search by title, author, year and availability, with paging and sorting
- **Loans:** up to 2 books at a time, and a book can only be on loan to one person
- **Interactive docs:** try every endpoint in the browser with Swagger

## Built with

Java 21, Spring Boot 4.1 (Web MVC, Security, Data JPA, Validation), PostgreSQL 17, Flyway, Docker, JUnit 5, Mockito and Testcontainers

## Run it

You only need [Docker](https://www.docker.com/products/docker-desktop/).

1. Clone the project and create your settings file:

   ```bash
   git clone https://github.com/jessed555/Library_Management.git
   cd Library_Management
   cp .env.example .env
   ```

2. Open `.env` and fill in `DB_PASSWORD` and `JWT_SECRET`. You can choose any password. Generate the secret with one of these:

   ```bash
   # Mac, Linux or Git Bash
   openssl rand -base64 32
   ```

   ```powershell
   # Windows PowerShell
   $b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
   ```

3. Start the app and its database:

   ```bash
   docker compose up --build
   ```

4. Open **http://localhost:8080/swagger-ui.html**.

The API uses port 8080 and the database uses port 5433. To stop the app, press `Ctrl+C`. Your data is kept for next time.

## Try it

The easiest way is the Swagger page: run **POST /auth/register**, copy the token, click **Authorize** and paste it in.

You can also use the command line (Mac, Linux or Git Bash).

**1. Create an account.** The response contains your token:

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name": "Jane Reader", "email": "jane@example.com", "password": "example-password"}'

TOKEN=paste-your-token-here
```

**2. Make yourself an admin.** New accounts are always normal users, and there are no books until an admin adds some. Run this while the app is running:

```bash
docker compose exec db psql -U postgres -d library_db -c "UPDATE users SET role = 'ADMIN' WHERE email = 'jane@example.com';"
```

It prints `UPDATE 1` if it worked. Your token keeps working, so you don't need to log in again.

**3. Add a book, find it and borrow it:**

```bash
curl -X POST http://localhost:8080/books \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"title": "The Hobbit", "author": "J.R.R. Tolkien", "isbn": "9780547928227", "publishedYear": 1937}'

curl "http://localhost:8080/books/search?title=hobbit&available=true&sort=title" \
  -H "Authorization: Bearer $TOKEN"

# Use the id from the search result
curl -X POST http://localhost:8080/loans \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"bookId": 1}'
```

## Endpoints

| Endpoint | What it does | Who can use it |
|---|---|---|
| `POST /auth/register` | Create an account | Anyone |
| `POST /auth/login` | Log in | Anyone |
| `GET /books` | List all books | Logged in |
| `GET /books/search` | Search with filters | Logged in |
| `GET /books/startsWith/{word}` | Find titles that start with a word | Logged in |
| `GET /books/{id}` | Get one book | Logged in |
| `POST /books` | Add a book | Admin |
| `PUT /books/{id}` | Update a book | Admin |
| `DELETE /books/{id}` | Delete a book that was never borrowed | Admin |
| `POST /loans` | Borrow a book | Logged in |
| `PUT /loans/{loanId}/return` | Return a book | Borrower or admin |
| `GET /loans/me` | List your loans | Logged in |
| `PATCH /users/me` | Update your profile | Logged in |
| `GET /users/{id}` | Get one user | That user or admin |
| `GET /users` | List all users | Admin |
| `DELETE /users/{id}` | Delete a user who has no loans | Admin |

## Tests

You need Java 21, and Docker must be running because the database tests start a temporary PostgreSQL container.

```bash
./mvnw test
```

On Windows PowerShell, use `.\mvnw.cmd test`.

- **Unit tests** check the service rules with Mockito.
- **Controller tests** check validation and status codes.
- **Integration tests** start the real server and send HTTP requests with real tokens, using a real PostgreSQL database.
- **Concurrency tests** send 8 borrow requests at the same moment and check that only the allowed ones succeed.

## How it works

Each request goes through these layers:

```
JWT filter → Controller → Service → Repository → PostgreSQL
```

Controllers handle HTTP and validation, services hold the library's rules, and repositories talk to the database. Flyway creates and updates the tables when the app starts.

**Two people borrowing the same book.** If two requests arrive together, both can see the book as available. `Book` has a JPA `@Version` field, so the database accepts only the first change. The other request gets a `409 Conflict` and nothing is saved for it. `User` has one too, so nobody can pass the 2-book limit by sending several requests at once.

**Tokens use the user ID, not the email.** People can change their email without being logged out.

**Books and users with loans can't be deleted.** This keeps the loan history complete.
