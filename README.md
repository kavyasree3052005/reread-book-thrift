# reread-book-thrift
Second-hand book thrift store backend built with Spring Boot and PostgreSQL, handling stock locking and safe payments.
# ReRead: Second-Hand Book Thrift Store

Buy and sell used books. Each book has only one copy, so the system must never sell it twice.

## Status
In development

## Tech Stack
Java 21, Spring Boot, PostgreSQL, Flyway

## Features
- [ ] Book listing and search
- [ ] Cart and orders
- [ ] Stock locking
- [ ] Idempotent payments
- [ ] Circuit breaker
- [ ] Notification service (Kafka)
- [ ] AI listing suggestions

## Run Locally
1. Start PostgreSQL (Docker)
2. Set database details in `application.properties`
3. Run `./mvnw spring-boot:run`

## API
| Method | Endpoint | Description |
|--------|----------|-------------|

## Design Decisions

## Test Results

3 users 
1)admin
2)buyers
3)sellers

actions:

Buyer

Register, login, profile, address (V2)
Books browse, search, filter (V1)
Book details paakka (V1)
Cart-la add/remove (V2)
Order panni pay (V1)
Order status, history (V1)
Order cancel, refund (V2)
Notification vaanga (V3)
Review ezhudha (V3)

Seller

Book submit: details, photo, condition, expected price (V2)
Submission status paakka (V2)
Pending submission edit/withdraw (V2)
Approve/reject notification (V3)
AI title, description suggestion (V3)

Admin

Book add, edit, remove (V1)
Price set, stock status maatha (V1)
Submissions approve/reject with reason (V2)
Orders paakka, status update: packed, shipped, delivered (V2)
Cancel and refund handle (V2)
Users block panna (V3)
Sales report (V3)

![alt text](image.png)
catalog module:
belongs to admin and buyer 

Catalog API contract (http://localhost:8081)

API	Used by	Success	Errors
POST /books	Admin	201	400
GET /books?search=&genre=	Buyer, Admin	200	
GET /books/{id}	Buyer, Admin	200	404
POST /books/{id}/reserve	Order service	200	404, 409
POST /books/{id}/release	Order service	200	404, 409
POST /books/{id}/sold	Order service	200	404, 409

com.reread.catalog/
├── entity/Book.java
├── repository/BookRepository.java
├── dto/          BookRequest, BookResponse, StockRequest
├── service/BookService.java
├── controller/   BookController, StockController
└── exception/    custom errors, GlobalExceptionHandler


IAM MODULE

What exactly will IAM do in ReRead?
IAM is responsible for knowing who the user is and what they are allowed to do.

ReRead has three types of users:
BUYER

Register, login, browse and purchase books.


SELLER

Register, login and access seller functionality.


ADMIN

Access administrative functionality.



2. Features we should build
Feature	Purpose
Registration	Create a buyer/seller account
Login	Authenticate existing users
Password hashing	Securely store passwords
JWT generation	Generate access tokens
JWT validation	Verify incoming requests
Role-based access	Control buyer/seller/admin permissions
Logout	Revoke or invalidate a session/token
Forgot password	Password recovery
Change password	Allow users to update passwords
Account status	Activate, deactivate or block accounts
We'll build the core authentication first and add password recovery and token revocation afterward.
3. How IAM communicates with other services
For example:
1. Buyer registers in IAM.
2. IAM creates the account.
3. Buyer logs in.
4. IAM verifies credentials and generates a JWT.
5. Buyer sends that JWT when accessing Catalog or Order.
6. Those services verify the token and authorize the request.

![alt text](image-1.png)


Proposed IAM project structure
We'll create an independent Spring Boot project:
iam-service/
│
├── src/main/java/com/reread/iam_service/
│   │
│   ├── entity/
│   ├── repository/
│   ├── dto/
│   ├── service/
│   ├── controller/
│   ├── security/
│   ├── config/
│   └── exception/
│
├── src/main/resources/
│
└── pom.xml

Option 1: Spring Security + custom IAM
- Build our own User, Role, Permission entities.
- Implement registration, login, role assignment and permission management.
- Use Spring Security for authentication and authorization.
- Issue and validate JWTs.
This gives us control over our IAM architecture and helps you learn the internals.

Option 2: Spring Authorization Server
- Provides OAuth 2.0 and OpenID Connect authorization-server capabilities.
- Handles standardized token issuance and authorization protocols.
- We still need to design our application's user and role management.
Documentation: Spring Authorization Server.

Option 3: Keycloak
- Dedicated identity and access management platform.
- Built-in user management, roles, groups, authentication flows and token issuance.
- Your Spring Boot services integrate with it rather than implementing everything themselves.
Documentation: Keycloak.


used here:
Keycloak + Spring Security
Recommended



- Keycloak: identity provider, authentication, user accounts, roles and token issuance.
- Spring Security: protects our Spring Boot microservices.
- PostgreSQL: application data and any application-specific authorization data we decide to manage ourselves.
- OAuth 2.0 / OIDC: standard protocols connecting everything.