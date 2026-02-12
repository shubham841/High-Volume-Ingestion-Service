# Ingestion API

A Spring Boot REST API for asynchronous CSV file ingestion and processing. This service accepts CSV files, validates data, and processes records asynchronously using a thread pool executor.

## Features

- ✅ **Asynchronous File Processing** - Non-blocking CSV file ingestion
- ✅ **CSV Data Validation** - Header and record-level validation
- ✅ **Thread Pool Configuration** - Configurable async executor with core/max pool sizes
- ✅ **Comprehensive Error Handling** - Global exception handler for consistent error responses
- ✅ **Logging & Monitoring** - Detailed logs for debugging and tracking
- ✅ **Health Check Endpoint** - Service availability monitoring

## Project Structure

```
ingestion-api/
├── src/main/java/com/shubham/ingestionapi/
│   ├── IngestionApiApplication.java          # Spring Boot entry point
│   ├── config/
│   │   └── AsyncConfig.java                  # Thread pool & async configuration
│   ├── controller/
│   │   ├── HealthCheck.java                  # Health check endpoint
│   │   └── IngestionApiController.java       # File upload endpoint
│   ├── service/
│   │   └── IngestionApiService.java          # CSV processing logic
│   └── exception/
│       ├── FileProcessingException.java      # Custom exception
│       └── GlobalExceptionHandler.java       # Centralized exception handling
├── src/main/resources/
│   └── application.properties                # Application configuration
└── pom.xml                                   # Maven dependencies
```

## API Endpoints

### 1. Health Check
Check if the service is running.

```http
GET /api/health
```

**Response:**
```json
{
  "status": "UP"
}
```

---

### 2. File Upload & Processing
Upload a CSV file for asynchronous processing.

```http
POST /api/upload
Content-Type: multipart/form-data

file: <CSV file>
```

**Request:**
- **Parameter:** `file` (MultipartFile, required)
- **Content-Type:** `multipart/form-data`

**Success Response (202 Accepted):**
```json
"Accepted for processing"
```

**Error Responses:**
- **400 Bad Request** - File is empty or invalid
- **500 Internal Server Error** - CSV header format invalid or processing failed

---

## CSV File Format

The service expects a CSV file with the following format:

### Header
```
id,name,email,age
```

### Data Rows
```
1,John Doe,john@example.com,25
2,Jane Smith,jane@example.com,30
3,Bob Johnson,bob@example.com,35
```

### Validation Rules

| Field | Rules |
|-------|-------|
| **id** | Must be a positive integer (> 0) |
| **name** | Cannot be empty or blank |
| **email** | Must contain '@' symbol |
| **age** | Must be an integer >= 18 |

### Notes:
- Header is case-insensitive
- Whitespace is automatically trimmed
- Invalid rows are logged but don't stop processing
- All 4 columns are required

---

## Configuration

### AsyncConfig.java
Thread pool configuration for async file processing:

```properties
Core Pool Size: 2              # Initial threads
Max Pool Size: 5               # Maximum concurrent threads
Queue Capacity: 50             # Pending task queue size
Thread Name Prefix: Ingestion- # Thread naming convention
```

Modify these values in `AsyncConfig.java` based on your requirements.

---

## Error Handling

The service uses a global exception handler that provides consistent error responses:

### Exception Types

| Exception | HTTP Status | Message |
|-----------|------------|---------|
| **IllegalArgumentException** | 400 | Invalid input |
| **FileProcessingException** | 500 | Error processing file: {details} |
| **Generic Exception** | 500 | Unexpected error occurred |

### Example Error Response
```json
"Invalid CSV header format. Expected: 'id,name,email,age', Got: 'ID, NAME, EMAIL, AGE'"
```

---

## Building & Running

### Prerequisites
- Java 11 or higher
- Maven 3.6.0 or higher

### Build
```bash
mvn clean package
```

### Run
```bash
java -jar target/ingestion-api-0.0.1-SNAPSHOT.jar
```

Or using Maven:
```bash
mvn spring-boot:run
```

### Default Port
The service runs on **http://localhost:8080**

---

## Application Properties

Edit `src/main/resources/application.properties` to configure:

```properties
server.port=8080
spring.application.name=Ingestion API
```

---

## Logging

The service uses SLF4J with Logback for logging. Logs include:

- **INFO** - Processing start/completion, row counts
- **WARN** - Individual row failures with details
- **ERROR** - Critical processing failures with stack traces

### Log Output Example
```
2026-02-12 10:15:30.123  INFO  18234 --- [Ingestion-1] IngestionApiService : Started processing in thread: Ingestion-1
2026-02-12 10:15:30.456  INFO  18234 --- [Ingestion-1] IngestionApiService : Starting ingestion for file: users.csv
2026-02-12 10:15:30.789  WARN  18234 --- [Ingestion-1] IngestionApiService : Row 5 failed: Age must be >= 18 | Data: 5,Alice,alice@example.com,17
2026-02-12 10:15:31.012  INFO  18234 --- [Ingestion-1] IngestionApiService : Successfully processed: 9/10 records (1 failed)
```

---

## Testing

### Using cURL

```bash
# Health check
curl -X GET http://localhost:8080/api/health

# Upload CSV file
curl -X POST http://localhost:8080/api/upload \
  -F "file=@users.csv"
```

### Using Postman

1. **Create a new POST request** to `http://localhost:8080/api/upload`
2. **Select Body → form-data**
3. **Add key:** `file` (type: File)
4. **Select your CSV file**
5. **Click Send**

### Sample CSV File (users.csv)
```csv
id,name,email,age
1,John Doe,john@example.com,25
2,Jane Smith,jane@example.com,30
3,Bob Johnson,bob@example.com,35
```

---

## Troubleshooting

### "Failed to process file" Error

**Causes & Solutions:**

1. **CSV Header Mismatch**
   - Ensure header is exactly: `id,name,email,age`
   - Header is case-insensitive, but column count must match
   - Check for extra spaces or commas

2. **Invalid Data Format**
   - `id` must be a valid positive number
   - `age` must be >= 18
   - `email` must contain '@'
   - Check application logs for specific row failures

3. **Empty File**
   - Ensure the CSV file is not empty and has at least a header row

4. **File Upload Issues**
   - Verify file is not corrupted
   - Ensure correct Content-Type: `multipart/form-data`
   - Check file size limits in Spring configuration

### Checking Logs

The service logs detailed information about processing:
- Individual row failures are logged as WARN (processing continues)
- Critical failures are logged as ERROR with stack traces
- Check console output or log files for debugging

---

## Performance Considerations

- **Async Processing** - The endpoint returns immediately (202 Accepted) while file processing happens in the background
- **Thread Pool** - Configured with 2 core threads and 5 max threads
- **Queue** - Up to 50 pending tasks can be queued
- **Memory** - File is streamed using BufferedReader (memory efficient)

---

## Dependencies

Key dependencies:
- **Spring Boot 3.x** - Web framework
- **Spring MVC** - REST endpoints
- **Lombok** - Reducing boilerplate code
- **SLF4J** - Logging facade
- **Jakarta Servlet** - Servlet API

---

## Future Enhancements

- [ ] Database persistence for processed records
- [ ] Bulk email notifications on completion
- [ ] Support for multiple file formats (JSON, XML)
- [ ] Rate limiting & request throttling
- [ ] Metrics & monitoring (Actuator, Prometheus)
- [ ] Batch processing optimization

---

## License

This project is proprietary and intended for internal use only.

---

## Support & Contact

For issues or questions, please contact the development team.

---

**Last Updated:** February 12, 2026

