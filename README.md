# Account Management Service

## Overview

The Account Management Service acts as a data source for the Account Modification Service, providing complete profile data for exchange updates while maintaining consistency with the Profile Service.

## Architecture

- **No Database Storage**: This service does not store profile data persistently
- **Profile Service Integration**: Fetches complete profile data on-demand via gRPC
- **Data Preparation**: Assembles complete data packages for account-modification-service
- **Sync Coordination**: Handles profile updates after modification completion

## Features

### Core Functionality
- **Profile Data Fetching**: Retrieves complete profiles from profile-service
- **Modification Data Preparation**: Packages data for exchange updates
- **Profile Sync**: Applies changes back to profile-service
- **Status Tracking**: Monitors modification progress

### Supported Modification Types
- **CONTACT_INFO**: Phone number, email updates
- **BANK_ACCOUNT**: Bank account additions/modifications
- **ADDRESS**: Permanent and correspondence address updates
- **DDPI_STATUS**: DDPI status updates for CDSL

## API Endpoints

### gRPC Service
```protobuf
service AccountManagementService {
    rpc GetCompleteProfile(GetProfileRequest) returns (EnhancedProfileResponse);
    rpc PrepareModificationData(ModificationRequest) returns (ModificationDataResponse);
    rpc SyncProfileChanges(SyncRequest) returns (SyncResponse);
    rpc GetModificationStatus(StatusRequest) returns (StatusResponse);
}
```

### HTTP Endpoints
- **Health Check**: `GET /actuator/health`
- **Service Info**: `GET /actuator/info`
- **Metrics**: `GET /actuator/metrics`

## Running Locally

### Prerequisites
- Java 24+
- Maven 3.8+
- Profile Service (running on localhost:9090)
- Kafka (optional, for event publishing)

### Build and Run
```bash
# Build the service
mvn clean compile

# Run the service
mvn spring-boot:run
```

The service will start on:
- **HTTP**: http://localhost:8081
- **gRPC**: localhost:9091
- **Actuator**: http://localhost:8081/actuator

## Configuration

### Application Properties
```yaml
server:
  port: 8081

spring:
  grpc:
    server:
      port: 9091

profile:
  service:
    grpc:
      host: localhost
      port: 9090
```

### Environment Variables
- `PROFILE_SERVICE_GRPC_HOST`: Profile service gRPC host
- `PROFILE_SERVICE_GRPC_PORT`: Profile service gRPC port
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka bootstrap servers

## Usage Examples

### Get Complete Profile
```bash
# Using grpcurl
grpcurl -plaintext -d '{"profile_id":"PROF_12345"}' \
  localhost:9091 account_management.AccountManagementService/GetCompleteProfile
```

### Prepare Modification Data
```bash
grpcurl -plaintext -d '{
  "profile_id": "PROF_12345",
  "modification_type": "contact_info",
  "modification_data": "{\"email\":\"new@example.com\",\"phone\":\"9876543210\"}"
}' localhost:9091 account_management.AccountManagementService/PrepareModificationData
```

### Sync Profile Changes
```bash
grpcurl -plaintext -d '{
  "profile_id": "PROF_12345",
  "modification_data": "{\"email\":\"new@example.com\"}",
  "profile_version": "2024-01-01 12:00:00"
}' localhost:9091 account_management.AccountManagementService/SyncProfileChanges
```

## Integration Guide

### With Account Modification Service
1. Account Modification Service calls `PrepareModificationData` to get complete profile data
2. Account Modification Service processes exchanges and updates
3. Account Modification Service calls `SyncProfileChanges` to apply changes back

### With Onboarding Service
1. Onboarding Service receives modification requests
2. Onboarding Service calls `PrepareModificationData` to get data package
3. Onboarding Service forwards to Account Modification Service

## Data Flow

```
Onboarding Service → Account Management Service → Profile Service
                    ↓
Account Modification Service ← Account Management Service
```

1. **Data Request**: Account Management Service fetches from Profile Service
2. **Data Preparation**: Assembles complete package for exchanges
3. **Modification Processing**: Account Modification Service handles exchanges
4. **Profile Sync**: Changes applied back to Profile Service

## Error Handling

### Retry Logic
- Automatic retry for gRPC failures (3 attempts)
- Exponential backoff between retries
- Circuit breaker pattern for service protection

### Error Responses
- Standard gRPC status codes
- Detailed error messages in response
- Logging for debugging and monitoring

## Monitoring

### Health Checks
- Service health endpoint
- gRPC service availability
- Profile Service connectivity

### Metrics
- Request/response counts
- Latency measurements
- Error rates
- Retry statistics

## Development

### Running Tests
```bash
# Unit tests
mvn test

# Integration tests
mvn test -P integration
```

### Code Style
- Uses Lombok for boilerplate reduction
- Spring Boot conventions
- gRPC best practices

## Deployment

### Docker Support
```dockerfile
FROM openjdk:24-jre-slim
COPY target/java-account-management-service-*.jar app.jar
EXPOSE 8081 9091
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Kubernetes
- Service discovery via Kubernetes DNS
- ConfigMaps for configuration
- Health checks for readiness/liveness

## Security

### Service-to-Service Authentication
- gRPC with TLS (production)
- Service mesh integration (optional)
- API key authentication (if needed)

### Data Protection
- Encryption in transit
- No persistent sensitive data
- Input validation and sanitization

## Troubleshooting

### Common Issues
1. **Profile Service Connection**: Verify host/port configuration
2. **gRPC Timeouts**: Check network connectivity and service availability
3. **JSON Parsing**: Validate modification data format
4. **Memory Usage**: Monitor for large profile data handling

### Debugging
- Enable DEBUG logging for detailed traces
- Use gRPC tools for testing
- Check service logs for error details

## Support

For issues and questions:
1. Check application logs
2. Verify service dependencies
3. Test with health endpoints
4. Review configuration settings
