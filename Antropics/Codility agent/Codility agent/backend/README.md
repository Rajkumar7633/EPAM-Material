# Code Assessment Platform - Backend Microservices

Professional coding assessment platform backend built with Spring Boot microservices architecture.

## Architecture Overview

The backend consists of 5 independent microservices that communicate via REST APIs, Kafka message broker, and Redis caching.

### Microservices

1. **Auth Service (Port 8001)**
   - User registration and authentication
   - JWT token generation and validation
   - User profile management
   - Role-based access control (Admin, Candidate)

2. **Test Management Service (Port 8002)**
   - Create and manage coding tests
   - Manage questions and test cases
   - Test configuration and scheduling
   - Test templates and question types

3. **Candidate Service (Port 8003)**
   - Manage test sessions and submissions
   - Handle test invitations
   - Track candidate test history
   - Session state management

4. **Execution Service (Port 8004)**
   - Execute submitted code in isolated Docker containers
   - Support multiple programming languages (Python, JavaScript, Java, C++)
   - Run test cases against solutions
   - Manage execution timeouts and resource limits
   - Return detailed execution results

5. **Scoring Service (Port 8005)**
   - Calculate test scores
   - Evaluate question submissions
   - Generate AI-based feedback (placeholder for agent integration)
   - Create leaderboards
   - Performance analytics

6. **API Gateway (Port 8000)**
   - Route requests to appropriate microservices
   - Centralized request handling
   - Load balancing across services

## Infrastructure Requirements

### Services
- **PostgreSQL 15+** - Primary database for all services
- **Redis** - Caching and session storage
- **Kafka** - Asynchronous message processing
- **Docker** - Container runtime for code execution

### Ports
- API Gateway: 8000
- Auth Service: 8001
- Test Service: 8002
- Candidate Service: 8003
- Execution Service: 8004
- Scoring Service: 8005
- PostgreSQL: 5432
- Redis: 6379
- Kafka: 9092
- Zookeeper: 2181

## Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- Git

### Local Development Setup

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd assessment-platform
   ```

2. **Start infrastructure services**
   ```bash
   docker-compose up -d postgres redis kafka zookeeper
   ```

   Wait for services to be healthy (approximately 30 seconds):
   ```bash
   docker-compose logs -f
   ```

3. **Initialize database**
   ```bash
   # The database schema is automatically initialized from the SQL script
   # Verify with:
   docker-compose exec postgres psql -U assessment_user -d assessment_db -c "\dt"
   ```

4. **Build all services**
   ```bash
   # From backend directory
   mvn clean install -DskipTests
   ```

5. **Run microservices individually or via Docker Compose**

   **Option A: Docker Compose (Recommended)**
   ```bash
   docker-compose up
   ```

   **Option B: Manual (for development)**
   ```bash
   # Auth Service
   mvn -pl auth-service spring-boot:run

   # Test Service (in another terminal)
   mvn -pl test-service spring-boot:run

   # Candidate Service
   mvn -pl candidate-service spring-boot:run

   # Execution Service
   mvn -pl execution-service spring-boot:run

   # Scoring Service
   mvn -pl scoring-service spring-boot:run

   # API Gateway
   mvn -pl api-gateway spring-boot:run
   ```

6. **Verify services are running**
   ```bash
   # Check all health endpoints
   curl http://localhost:8000/api/health
   curl http://localhost:8001/api/health
   curl http://localhost:8002/api/health
   curl http://localhost:8003/api/health
   curl http://localhost:8004/api/health
   curl http://localhost:8005/api/health
   ```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token
- `POST /api/auth/refresh` - Refresh token
- `POST /api/auth/validate` - Validate token
- `GET /api/users/{id}` - Get user details
- `PUT /api/users/{id}` - Update user profile

### Tests
- `GET /api/tests` - List all tests
- `POST /api/tests` - Create new test
- `GET /api/tests/{id}` - Get test details
- `PUT /api/tests/{id}` - Update test
- `DELETE /api/tests/{id}` - Delete test
- `GET /api/tests/{id}/questions` - Get test questions
- `POST /api/tests/{id}/questions` - Add question
- `PUT /api/tests/{id}/questions/{qid}` - Update question
- `DELETE /api/tests/{id}/questions/{qid}` - Delete question

### Candidate Sessions
- `GET /api/sessions` - List user sessions
- `POST /api/sessions` - Start new test session
- `GET /api/sessions/{id}` - Get session details
- `POST /api/sessions/{id}/submit` - Submit test
- `GET /api/invitations` - List candidate invitations
- `POST /api/invitations/{id}/accept` - Accept invitation
- `POST /api/invitations/{id}/reject` - Reject invitation

### Code Execution
- `POST /api/execute` - Execute code with test cases
- `GET /api/execution/{id}` - Get execution results
- `POST /api/stop/{id}` - Stop running execution
- `GET /api/languages` - Get supported languages

### Scoring
- `POST /api/score` - Calculate test score
- `POST /api/evaluate` - AI evaluation (placeholder for custom agents)
- `GET /api/scores/{sessionId}` - Get detailed scores
- `GET /api/leaderboard` - Get leaderboard
- `POST /api/feedback/{sessionId}` - Generate feedback

## Database Schema

The platform uses PostgreSQL with the following main tables:

### Core Tables
- `users` - User accounts
- `tests` - Test definitions
- `questions` - Individual test questions
- `test_cases` - Test cases for validation
- `test_sessions` - Candidate test instances
- `question_submissions` - Code submissions
- `code_executions` - Execution records
- `test_scores` - Scoring data
- `question_scores` - Per-question scores
- `feedback_records` - Feedback entries

See `scripts/01-init-schema.sql` for complete schema definition.

## Kafka Topics

The system uses Kafka for asynchronous communication:

- `submissions` - Code submission events
- `results` - Test result events
- `notifications` - System notification events
- `feedback-generation` - Feedback generation requests

## Configuration

### Environment Variables

Each service can be configured via environment variables:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/assessment_db
SPRING_DATASOURCE_USERNAME=assessment_user
SPRING_DATASOURCE_PASSWORD=assessment_password
JWT_SECRET=your-secret-key
JWT_EXPIRATION=86400000
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379
```

## Code Execution with Docker

The Execution Service uses Docker to safely run user-submitted code:

### Supported Languages
- Python 3.11
- JavaScript (Node.js 18)
- Java 17
- C++ (GCC 12)

### Execution Features
- **Isolation**: Each execution runs in a separate container
- **Resource Limits**: CPU, memory, and timeout limits
- **Test Cases**: Runs all test cases automatically
- **Output Capture**: Stdout and stderr captured
- **Error Handling**: Compile and runtime errors reported

## Scoring and AI Integration

### Scoring Service Endpoints for Agent Integration

The Scoring Service includes placeholder endpoints for integrating custom AI agents:

```java
// Placeholder method for future AI agent integration
@PostMapping("/api/evaluate")
public ResponseEntity<?> evaluateWithAgent(@RequestBody EvaluationRequest request) {
    // TODO: Implement agent integration here
    // This is where you would call your custom AI agent
    // Examples:
    // - LangChain with custom prompts
    // - AutoGen with multi-agent setup
    // - Ollama for local LLMs
    // - Custom ML models
    
    /*
    Example integration pattern:
    
    1. Send submission data to your agent
    2. Agent analyzes code for:
       - Code quality
       - Best practices
       - Edge case handling
       - Performance optimization
    3. Return structured feedback
    */
}
```

### For Custom Agent Implementation

1. **Define evaluation criteria**
2. **Implement agent interface**
3. **Integrate with scoring logic**
4. **Add to Kafka event pipeline**

Example agent implementation:
```python
# agents/code_evaluator.py
from langchain.llms import OpenAI
from langchain.chains import LLMChain

class CodeEvaluator:
    def evaluate(self, code: str, question: str) -> dict:
        # Your agent logic here
        pass
```

## Development Guidelines

### Code Style
- Follow Spring Boot conventions
- Use dependency injection
- Implement proper error handling
- Add comprehensive logging

### Testing
```bash
# Run tests for a specific service
mvn -pl auth-service test

# Run all tests
mvn test

# Skip tests during build
mvn clean install -DskipTests
```

### Logging
- Use SLF4J with Logback
- Log at appropriate levels (DEBUG, INFO, WARN, ERROR)
- Include context information

## Deployment

### Docker Image Building
```bash
# Build specific service image
docker build -t assessment-auth-service:1.0 ./auth-service

# Push to registry
docker push your-registry/assessment-auth-service:1.0
```

### Kubernetes Deployment
See deployment manifests in `k8s/` directory (add if needed)

## Monitoring and Logs

### Health Checks
```bash
curl http://localhost:8000/api/health
```

### Service Logs
```bash
# Docker Compose logs
docker-compose logs -f <service-name>

# Kubernetes logs
kubectl logs -f deployment/<service-name>
```

### Metrics (Spring Actuator)
```bash
# Service metrics
curl http://localhost:8001/actuator/metrics

# Health details
curl http://localhost:8001/actuator/health/db
```

## Troubleshooting

### Database Connection Issues
```bash
# Check PostgreSQL is running
docker-compose logs postgres

# Test connection
docker-compose exec postgres psql -U assessment_user -d assessment_db
```

### Kafka Issues
```bash
# Check Kafka is running
docker-compose logs kafka

# List topics
docker-compose exec kafka kafka-topics --list --bootstrap-server localhost:9092
```

### Service Startup Issues
1. Check port availability
2. Verify all dependencies are running
3. Check logs for detailed error messages
4. Ensure database schema is initialized

## API Documentation

Detailed API documentation is available at:
- `docs/API.md` - Complete API reference
- `docs/ARCHITECTURE.md` - Architecture details
- Service-specific docs in each service's `README.md`

## Security Considerations

- All endpoints except auth require valid JWT token
- Passwords are bcrypt hashed (cost factor: 10)
- Database credentials should be environment variables
- Enable HTTPS in production
- Implement rate limiting
- Add CORS configuration as needed
- Use Redis for session management

## Support and Contribution

For issues, suggestions, or contributions:
1. Create GitHub issue with detailed description
2. Include service logs and error messages
3. Submit pull request for bug fixes/features
4. Follow code style guidelines

## License

This project is part of the Code Assessment Platform suite.
