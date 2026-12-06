# MailFlow Email Campaign

## About the Project

MailFlow Email Campaign is a backend application developed using Java and Spring Boot. It simplifies bulk email communication by allowing users to upload recipient information through CSV files and send customized emails automatically.

The system processes recipient data, checks email validity, eliminates duplicate entries, sends personalized emails, and maintains campaign records in a MySQL database.

## Technology Stack

- Java 25
- Spring Boot 4.2.0
- Spring Data JPA
- MySQL Database
- Spring Mail
- Apache Commons CSV
- RESTful Web Services
- Swagger UI / OpenAPI
- Maven
- Eclipse IDE

## Main Functionalities

- Import recipient information from CSV files.
- Verify CSV file structure and required headers.
- Accept different arrangements of CSV columns.
- Identify and filter invalid email addresses.
- Prevent duplicate email entries.
- Generate customized emails using recipient names.
- Deliver emails through Gmail SMTP.
- Maintain successful and unsuccessful delivery statistics.
- Calculate campaign success percentages.
- Save campaign information in MySQL.
- Retrieve previously executed campaigns.
- Find individual campaigns using their unique IDs.
- Modify existing campaign details.
- Remove campaign records.
- Retrieve campaign records using pagination and sorting.
- Explore and test endpoints through Swagger UI.

## Application Workflow

1. User uploads a CSV file containing recipient information.
2. Application reads and validates the uploaded data.
3. Invalid and repeated email addresses are filtered out.
4. Personalized email content is prepared for valid recipients.
5. Emails are sent using the configured SMTP server.
6. Delivery statistics are generated.
7. Campaign details are saved in the database.

## System Design

```text
        User / API Client
                |
                v
       REST Controller
                |
                v
        Service Layer
                |
                v
       Business Processing
                |
          -------------
          |           |
          v           v
       Utility    Repository
          |           |
          |           v
          |        MySQL DB
          |
          v
      CSV / Email
       Processing
```

## Sample CSV Input

The application accepts recipient details in the following format:

```csv
name,email
Lakshmi,lakshmi@example.com
Rahul,rahul@example.com
```

It also supports CSV files where the email column appears before the name column.

## API Testing

The application provides interactive API documentation through Swagger UI.

Swagger URL:

http://localhost:8080/swagger-ui/index.html

Users can execute and verify the available REST API operations directly from the browser.

## Database Setup

First, create the database in MySQL:

```sql
CREATE DATABASE personalized_email_campaign;
```

Configure the following environment variables before running the application:

- `DB_USERNAME` – MySQL username
- `DB_PASSWORD` – MySQL password
- `MAIL_USERNAME` – Gmail account
- `MAIL_PASSWORD` – Gmail application password

**Security Note:** Credentials and sensitive configuration values should be stored securely and must not be uploaded to a public GitHub repository.

## Installation and Execution

1. Clone the project repository from GitHub.
2. Import the project into Eclipse as an existing Maven project.
3. Configure the MySQL database.
4. Set the required database and email environment variables.
5. Allow Maven to download the required dependencies.
6. Start the Spring Boot application.
7. Visit Swagger UI to access and test the APIs.

## Possible Future Improvements

- Introduce scheduled email delivery.
- Provide reusable email templates.
- Enable file attachments in campaigns.
- Add authentication and role-based access control.

## Author

Java Developer
