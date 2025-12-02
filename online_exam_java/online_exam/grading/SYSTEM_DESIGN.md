# Online Examination System - System Design

## System Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Client    │    │   Mobile App    │    │   Admin Panel   │
│   (Students)    │    │   (Students)    │    │   (Faculty)     │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │     Load Balancer         │
                    └─────────────┬─────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │   Spring Boot Application │
                    │                           │
                    │  ┌─────────────────────┐  │
                    │  │  Security Layer     │  │
                    │  │  (JWT + Spring)     │  │
                    │  └─────────────────────┘  │
                    │                           │
                    │  ┌─────────────────────┐  │
                    │  │  Controller Layer   │  │
                    │  │  (REST APIs)        │  │
                    │  └─────────────────────┘  │
                    │                           │
                    │  ┌─────────────────────┐  │
                    │  │  Service Layer      │  │
                    │  │  (Business Logic)   │  │
                    │  └─────────────────────┘  │
                    │                           │
                    │  ┌─────────────────────┐  │
                    │  │  Repository Layer   │  │
                    │  │  (Data Access)      │  │
                    │  └─────────────────────┘  │
                    └─────────────┬─────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │     Database Layer        │
                    │   (H2/MySQL/PostgreSQL)   │
                    └───────────────────────────┘
```

## Database Schema (ER Diagram)

```
┌─────────────────┐         ┌─────────────────┐         ┌─────────────────┐
│      Users      │         │      Exams      │         │    Questions    │
├─────────────────┤         ├─────────────────┤         ├─────────────────┤
│ id (PK)         │    ┌────│ id (PK)         │    ┌────│ id (PK)         │
│ username        │    │    │ title           │    │    │ questionText    │
│ email           │    │    │ description     │    │    │ questionType    │
│ password        │    │    │ durationMinutes │    │    │ options         │
│ fullName        │    │    │ startTime       │    │    │ correctAnswer   │
│ role            │    │    │ endTime         │    │    │ points          │
│ enabled         │    │    │ isActive        │    │    │ subject         │
│ createdAt       │    │    │ totalMarks      │    │    │ difficulty      │
└─────────────────┘    │    │ createdAt       │    │    │ createdAt       │
                       │    │ createdBy (FK)  │────┘    │ createdBy (FK)  │────┐
                       │    └─────────────────┘         └─────────────────┘    │
                       │                                                       │
                       │                                                       │
┌─────────────────┐    │    ┌─────────────────┐         ┌─────────────────┐    │
│  ExamAttempts   │    │    │ ExamQuestions   │         │ StudentAnswers  │    │
├─────────────────┤    │    │ (Join Table)    │         ├─────────────────┤    │
│ id (PK)         │    │    ├─────────────────┤         │ id (PK)         │    │
│ user_id (FK)    │────┘    │ exam_id (FK)    │         │ examAttempt(FK) │────┐
│ exam_id (FK)    │─────────│ question_id(FK) │─────────│ question_id(FK) │    │
│ startTime       │         └─────────────────┘         │ selectedAnswer  │    │
│ endTime         │                                     │ isCorrect       │    │
│ submittedAt     │                                     │ pointsEarned    │    │
│ score           │                                     └─────────────────┘    │
│ totalQuestions  │                                                            │
│ status          │         ┌─────────────────┐                                │
└─────────────────┘         │    Feedback     │                                │
                            ├─────────────────┤                                │
                            │ id (PK)         │                                │
                            │ user_id (FK)    │────────────────────────────────┘
                            │ exam_id (FK)    │
                            │ rating          │
                            │ comments        │
                            │ submittedAt     │
                            └─────────────────┘
```

## Module Architecture

### 1. User Management Module
```
UserController
    ├── AuthController (Login/Register)
    ├── UserService
    │   ├── User Registration
    │   ├── Authentication
    │   └── Profile Management
    └── UserRepository
```

### 2. Question Bank Module
```
QuestionController
    ├── QuestionService
    │   ├── Question Creation
    │   ├── Question Management
    │   ├── Subject Categorization
    │   └── Difficulty Levels
    └── QuestionRepository
```

### 3. Exam Engine Module
```
ExamController
    ├── ExamService
    │   ├── Exam Creation
    │   ├── Exam Scheduling
    │   ├── Timer Management
    │   └── Exam Status Control
    └── ExamRepository
```

### 4. Exam Attempt Module
```
ExamAttemptController
    ├── ExamAttemptService
    │   ├── Session Management
    │   ├── Answer Submission
    │   ├── Auto-Grading
    │   └── Result Calculation
    ├── ExamAttemptRepository
    └── StudentAnswerRepository
```

### 5. Feedback Module
```
FeedbackController
    ├── FeedbackService
    │   ├── Feedback Collection
    │   ├── Rating System
    │   └── Analytics
    └── FeedbackRepository
```

## Security Architecture

### Authentication Flow
```
1. User Login Request
   ↓
2. Spring Security Authentication
   ↓
3. JWT Token Generation
   ↓
4. Token Response to Client
   ↓
5. Subsequent Requests with JWT
   ↓
6. JWT Validation & Authorization
   ↓
7. Access to Protected Resources
```

### Role-Based Access Control
```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   STUDENT   │    │   FACULTY   │    │    ADMIN    │
├─────────────┤    ├─────────────┤    ├─────────────┤
│ Take Exams  │    │ All Student │    │ All Faculty │
│ View Results│    │ Permissions │    │ Permissions │
│ Submit      │    │ +           │    │ +           │
│ Feedback    │    │ Create Exams│    │ User Mgmt   │
│             │    │ Manage      │    │ System      │
│             │    │ Questions   │    │ Config      │
│             │    │ View Reports│    │ Analytics   │
└─────────────┘    └─────────────┘    └─────────────┘
```

## API Design Patterns

### RESTful API Structure
```
/api/auth/*          - Authentication endpoints
/api/users/*         - User management
/api/exams/*         - Exam operations
/api/questions/*     - Question bank
/api/attempts/*      - Exam attempts
/api/feedback/*      - Feedback system
```

### Response Format
```json
{
  "success": true,
  "data": { ... },
  "message": "Operation successful",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Error Response Format
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid input data",
    "details": [ ... ]
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Data Flow Diagrams

### Exam Taking Process
```
Student Login
    ↓
Browse Available Exams
    ↓
Start Exam Attempt
    ↓
Load Questions
    ↓
Answer Questions (Auto-save)
    ↓
Submit Exam / Auto-submit on Timeout
    ↓
Auto-Grading Process
    ↓
Calculate Score
    ↓
Display Results
    ↓
Optional Feedback Submission
```

### Exam Creation Process
```
Faculty Login
    ↓
Access Question Bank
    ↓
Select/Create Questions
    ↓
Configure Exam Settings
    ↓
Set Schedule & Duration
    ↓
Publish Exam
    ↓
Monitor Attempts
    ↓
View Results & Analytics
```

## Performance Considerations

### Scalability Features
- Stateless JWT authentication
- Database connection pooling
- Lazy loading for large datasets
- Pagination for list endpoints
- Caching for frequently accessed data

### Optimization Strategies
- Database indexing on frequently queried fields
- Connection pooling for database access
- Async processing for non-critical operations
- CDN for static resources
- Load balancing for high availability

## Deployment Architecture

### Development Environment
```
Local Machine
├── H2 In-Memory Database
├── Embedded Tomcat Server
└── File-based Logging
```

### Production Environment
```
Load Balancer
├── Application Server 1
├── Application Server 2
└── Application Server N
    ↓
Database Cluster
├── Primary Database
└── Read Replicas
    ↓
External Services
├── File Storage (AWS S3)
├── Email Service
└── Monitoring Tools
```

## Security Measures

### Data Protection
- Password encryption using BCrypt
- JWT token-based authentication
- HTTPS enforcement
- Input validation and sanitization
- SQL injection prevention

### Access Control
- Role-based permissions
- Method-level security
- Session management
- CORS configuration
- Rate limiting

## Monitoring & Analytics

### System Metrics
- Response time monitoring
- Error rate tracking
- Database performance
- Memory and CPU usage
- User activity analytics

### Business Metrics
- Exam completion rates
- Average scores
- Question difficulty analysis
- User engagement metrics
- Feedback ratings

This system design provides a robust, scalable, and secure foundation for the online examination platform with comprehensive features for all stakeholders.