# Python Service

This service provides an online Python code execution API. It is part of a multi-language online compiler system,
designed to be used as a microservice within a larger architecture (see sibling services: cpp, java, ApiGateway,
eurekaServer).

## Features

- Accepts Python code via REST API
- Executes code securely in a sandboxed environment
- Returns execution output and error messages
- Health check endpoint

## Project Structure

```
python/
├── src/
│   └── main/
│       ├── java/com/compiler/python/
│       │   ├── PythonApplication.java           # Spring Boot main class
│       │   ├── controller/
│       │   │   ├── PythonCompilerController.java # REST endpoints
│       │   │   └── HealthCheck.java              # Health check endpoint
│       │   ├── dto/
│       │   │   ├── CodeRequest.java              # Request DTO
│       │   │   └── CodeResponse.java             # Response DTO
│       │   └── service/
│       │       └── PythonCompilerService.java    # Execution logic
│       └── resources/
│           └── application.yml                   # Spring config
├── build.gradle                                  # Gradle build file
└── ...
```

## API Endpoints

### 1. Run Python Code

- **POST** `/python/compile`
- **Request Body:**
  ```json
  {
    "code": "print('Hello, World!')"
  }
  ```
- **Response:**
  ```json
  {
    "output": "Hello, World!\n",
    "errors": "",
    "success": true
  }
  ```

### 2. Health Check

- **GET** `/python/health`
- **Response:**
  ```json
  { "status": "UP" }
  ```

## How It Works

- Receives Python code as a string
- Writes code to a temporary file
- Invokes `python` interpreter to execute the code
- Captures stdout, stderr, and exit status
- Returns results in a JSON response

## Prerequisites

- Java 17+
- Gradle
- Python 3.x installed and available in PATH

## Build & Run

### Build

```
./gradlew build
```

### Run (Standalone)

```
./gradlew bootRun
```

### Run (JAR)

```
java -jar build/libs/python-0.0.1-SNAPSHOT.jar
```

## Configuration

Edit `src/main/resources/application.yml` for port and other Spring Boot settings.

## Security Notes

- Code execution is sandboxed, but always review and harden security for production use.
- Consider using containers or VMs for additional isolation.

## Example Usage (cURL)

```
curl -X POST http://localhost:8080/python/compile \
  -H "Content-Type: application/json" \
  -d '{"code": "print(\\"Hello!\\")"}'
```

