KL Expense – Microservices Architecture

Overview
--------
KL Expense is a modern expense management application built with a microservices architecture. The backend is developed in Java using the Spring Boot framework, ensuring robustness, scalability, and maintainability.

Architecture (High Level)
--------------------------
[Client] -> [API Gateway (future)] -> [GateKeeper] -> [Cognito]
                                                                             -> [SQS FIFO] -> [User Service] -> [PostgreSQL]
[Expense Service] -> [Category Service / Account Types Service / Currency Service / Role Service]

Microservices Structure
------------------------
1. GateKeeper
   - Manages user signup, signin, password reset, and group assignment.
   - Integrates with AWS Cognito using client secret.
   - Only admins can manage group memberships.

2. User Service
   - Connects to PostgreSQL to manage user data.
   - Subscribes to AWS SQS FIFO queue for post-signup user details.
   - Adds new users to the database.

3. Role Service
   - Manages user roles.

4. Currency Service
   - Manages supported currencies and operations.

5. Category Service
   - Manages expense categories.

6. Account Types Service
   - Manages account types.

7. Expense Service
   - Handles creation and management of expenses.

Authentication & User Flow
---------------------------
- AWS Cognito is used for authentication with three groups:
  - USER: Read-only (default after signup)
  - SUPER-USER: Read and write
  - ADMIN: Full access
- Signup triggers a Lambda (PostConfirmationHandler) that sends user details to an SQS FIFO queue.
- User Service consumes the queue and stores user data in PostgreSQL.

API Documentation
------------------
- OpenAPI documentation is available for GateKeeper.
- Other services will be documented as the architecture stabilizes.

Technologies Used
------------------
- Backend: Java (Spring Boot)
- Database: PostgreSQL
- Authentication: AWS Cognito
- Messaging: AWS SQS (FIFO)
- Serverless: AWS Lambda
- API Docs: OpenAPI

Ideas for Improvement
----------------------
- Expense Reports Generation: Monthly summaries, category breakdowns, trends.
- AI-Powered Analysis:
  - Auto-categorize expenses.
  - Suggest cheaper or better alternatives.
  - Personalized spending recommendations.

Notes
------
- Deployment has not been done yet; all services run on localhost.
- Minor discrepancies exist in service structure; expected to be resolved this week.
- Plan to finalize signup/login with token validation per service.
- Issue: Cognito does not include user group in token, making role-based signin difficult.
  - Any ideas or suggestions are welcome!

Getting Started
----------------
1. Clone the repository.
2. Configure environment variables.
3. Deploy AWS infrastructure (Cognito, SQS, Lambda).
4. Run services via Docker Compose or Kubernetes.
5. Access APIs through the Gateway.

Contributing
-------------
PRs welcome! Please open an issue for major changes.
- Keep modules independent.
- Prefer contract tests between services.
