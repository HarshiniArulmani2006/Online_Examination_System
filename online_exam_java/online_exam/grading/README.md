# Online Examination System - Secure Auto-Grading & Result Portal

A comprehensive online examination platform built with Spring Boot that enables institutions to conduct digital assessments with automatic grading and result management.

## Features

### Core Functionality
- **Role-based Authentication**: Students, Faculty, and Admin access levels
- **Exam Management**: Create, schedule, and manage exams with time controls
- **Question Bank**: Comprehensive question management with multiple types
- **Auto-Grading**: Automatic evaluation of objective questions
- **Real-time Results**: Instant score calculation and result display
- **Feedback System**: Student feedback collection and analysis

### Security Features
- JWT-based authentication
- Role-based access control
- Input validation and error handling
- Secure API endpoints

## Technology Stack

- **Backend**: Spring Boot 3.5.7, Java 21
- **Database**: H2 (In-memory for demo), MySQL support available
- **Security**: Spring Security with JWT
- **Frontend**: Thymeleaf templates
- **Build Tool**: Maven

## Quick Start

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Running the Application

1. **Clone and navigate to the project**
   ```bash
   cd online_exam_java/online_exam/grading
   ```

2. **Build and run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

3. **Access the application**
   - Web Interface: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
   - API Base URL: http://localhost:8080/api

### Default Users
The system initializes with sample data:

| Username | Password | Role | Email |
|----------|----------|------|-------|
| admin | admin123 | ADMIN | admin@exam.com |
| faculty1 | faculty123 | FACULTY | faculty@exam.com |
| student1 | student123 | STUDENT | student@exam.com |

## API Documentation

### Authentication Endpoints

#### POST /api/auth/login
Login with username and password
```json
{
  "username": "student1",
  "password": "student123"
}
```

#### POST /api/auth/register
Register a new user
```json
{
  "username": "newuser",
  "email": "user@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "role": "STUDENT"
}
```

### Exam Management

#### GET /api/exams
Get all exams

#### GET /api/exams/active
Get currently active exams

#### POST /api/exams (Faculty/Admin only)
Create a new exam
```json
{
  "title": "Java Programming Quiz",
  "description": "Basic Java concepts",
  "durationMinutes": 60,
  "startTime": "2024-01-15T10:00:00",
  "endTime": "2024-01-15T18:00:00",
  "questionIds": [1, 2, 3, 4]
}
```

#### POST /api/exams/{id}/start
Start an exam attempt

### Question Management

#### GET /api/questions
Get all questions

#### POST /api/questions (Faculty/Admin only)
Create a new question
```json
{
  "questionText": "What is the capital of France?",
  "questionType": "MULTIPLE_CHOICE",
  "options": ["London", "Berlin", "Paris", "Madrid"],
  "correctAnswer": "Paris",
  "points": 2,
  "subject": "Geography",
  "difficulty": "EASY"
}
```

### Exam Attempts

#### GET /api/attempts/my-attempts
Get user's exam attempts

#### POST /api/attempts/{id}/submit-answer
Submit an answer during exam
```json
{
  "questionId": 1,
  "selectedAnswer": "Paris"
}
```

#### POST /api/attempts/{id}/submit
Submit the complete exam

### Feedback System

#### POST /api/feedback
Submit exam feedback
```json
{
  "examId": 1,
  "rating": 4,
  "comments": "Great exam experience"
}
```

## Database Schema

### Core Entities

#### Users
- id, username, email, password, fullName, role, enabled, createdAt

#### Exams
- id, title, description, durationMinutes, startTime, endTime, isActive, totalMarks, createdAt, createdBy

#### Questions
- id, questionText, questionType, options, correctAnswer, points, subject, difficulty, createdAt, createdBy

#### ExamAttempts
- id, user, exam, startTime, endTime, submittedAt, score, totalQuestions, status

#### StudentAnswers
- id, examAttempt, question, selectedAnswer, isCorrect, pointsEarned

#### Feedback
- id, user, exam, rating, comments, submittedAt

## System Architecture

### Modules

1. **User Management Module**
   - Authentication and authorization
   - Role-based access control
   - User profile management

2. **Question Bank Module**
   - Question creation and management
   - Multiple question types support
   - Subject and difficulty categorization

3. **Exam Engine Module**
   - Exam scheduling and management
   - Timer control and session management
   - Auto-submission on timeout

4. **Auto-Grading Module**
   - Automatic answer evaluation
   - Score calculation
   - Result generation

5. **Result Dashboard Module**
   - Performance analytics
   - Grade summaries
   - Statistical reports

6. **Feedback Module**
   - Student feedback collection
   - Rating system
   - Feedback analysis

### Security Implementation

- **JWT Authentication**: Stateless authentication with token-based security
- **Role-based Authorization**: Method-level security with @PreAuthorize
- **Input Validation**: Bean validation with custom constraints
- **Error Handling**: Comprehensive exception handling

## Configuration

### Database Configuration
The application uses H2 in-memory database by default. To use MySQL:

1. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/online_exam_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

2. Add MySQL dependency in `pom.xml`

### JWT Configuration
```properties
jwt.secret=mySecretKey
jwt.expiration=86400000
```

## Testing

### Sample API Calls

1. **Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"student123"}'
```

2. **Get Active Exams**
```bash
curl -X GET http://localhost:8080/api/exams/active \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

3. **Start Exam**
```bash
curl -X POST http://localhost:8080/api/exams/1/start \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Development

### Project Structure
```
src/main/java/com/exam/grading/
├── config/          # Security and configuration
├── controller/      # REST API controllers
├── entity/          # JPA entities
├── repository/      # Data access layer
├── security/        # JWT and authentication
└── service/         # Business logic layer
```

### Adding New Features

1. **New Entity**: Create in `entity/` package with JPA annotations
2. **Repository**: Extend JpaRepository in `repository/` package
3. **Service**: Implement business logic in `service/` package
4. **Controller**: Create REST endpoints in `controller/` package
5. **Security**: Add authorization rules in SecurityConfig

## Deployment

### Production Considerations

1. **Database**: Use production database (MySQL/PostgreSQL)
2. **Security**: 
   - Use strong JWT secret
   - Enable HTTPS
   - Implement rate limiting
3. **Monitoring**: Add logging and monitoring
4. **Backup**: Implement database backup strategy

### Docker Deployment
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/grading-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement changes with tests
4. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Create an issue in the repository
- Check the documentation
- Review the API endpoints

---

**Note**: This is a demonstration system. For production use, implement additional security measures, comprehensive testing, and proper deployment practices.