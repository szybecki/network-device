# Network Device API

REST API for managing network device deployments. Supports registering devices (Gateways, Switches, Access Points), retrieving device information, and visualizing network topology.

## Features

- ✅ Register network devices with uplink relationships
- ✅ Retrieve all devices sorted by type (Gateway > Switch > Access Point)
- ✅ Find devices by MAC address
- ✅ Visualize complete network topology as a tree structure
- ✅ Get topology subtree from any device
- ✅ MAC address validation
- ✅ Comprehensive error handling
- ✅ Swagger UI for API testing
- ✅ Full test coverage (unit + integration tests)

## Prerequisites

- Java 21 or higher
- Maven 3.6+

## Build and Run

### Using installed Maven

```bash
# Build the project
mvn clean package

# Run the application (dev profile by default)
mvn spring-boot:run
```

The application will start on **http://localhost:8080**

### Development Profile

By default, the application runs with the `dev` profile, which:
- Uses **H2 in-memory database**
- Loads **initial sample data** for easier development and testing
- Sample data includes a basic network topology: Gateway → Switch → Access Point

## API Documentation

Once the application is running, access the interactive Swagger UI:

**http://localhost:8080/swagger-ui.html**

OpenAPI JSON specification: **http://localhost:8080/api-docs**

## API Endpoints

### 1. Register a Device

Registers a new device in the network deployment.

**Endpoint:** `POST /api/devices`

**Request Body:**
```json
{
  "deviceType": "GATEWAY",
  "macAddress": "00:11:22:33:44:55",
  "uplinkMacAddress": null
}
```

**Response:** `201 Created`
```json
{
  "deviceType": "GATEWAY",
  "macAddress": "00:11:22:33:44:55"
}
```

**Device Types:**
- `GATEWAY` - Access point to another network
- `SWITCH` - Connects devices on a computer network
- `ACCESS_POINT` - Connects devices via Wi-Fi

**MAC Address Format:**
- Colon format: `00:11:22:33:44:55`
- Dash format: `00-11-22-33-44-55`

---

### 2. Get All Devices

Retrieves all registered devices sorted by type.

**Endpoint:** `GET /api/devices`

**Response:** `200 OK`
```json
[
  {
    "deviceType": "GATEWAY",
    "macAddress": "00:00:00:00:00:01"
  },
  {
    "deviceType": "SWITCH",
    "macAddress": "00:00:00:00:00:02"
  },
  {
    "deviceType": "ACCESS_POINT",
    "macAddress": "00:00:00:00:00:03"
  }
]
```

---

### 3. Get Device by MAC Address

Retrieves a specific device by its MAC address.

**Endpoint:** `GET /api/devices/{macAddress}`

**Response:** `200 OK`
```json
{
  "deviceType": "GATEWAY",
  "macAddress": "00:00:00:00:00:01"
}
```

---

### 4. Get Network Topology

Retrieves the complete network topology as a tree structure.

**Endpoint:** `GET /api/devices/topology`

**Response:** `200 OK`
```json
[
  {
    "macAddress": "00:00:00:00:00:01",
    "children": [
      {
        "macAddress": "00:00:00:00:00:02",
        "children": [
          {
            "macAddress": "00:00:00:00:00:03",
            "children": []
          }
        ]
      }
    ]
  }
]
```

---

### 5. Get Topology from Device

Retrieves network topology starting from a specific device.

**Endpoint:** `GET /api/devices/topology/{macAddress}`

**Response:** `200 OK`
```json
{
  "macAddress": "00:00:00:00:00:02",
  "children": [
    {
      "macAddress": "00:00:00:00:00:03",
      "children": []
    }
  ]
}
```

---

## Usage Examples

### Example 1: Simple Network

Create a simple network: Gateway → Switch → Access Point

```bash
# 1. Register Gateway
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{
    "deviceType": "GATEWAY",
    "macAddress": "00:00:00:00:00:01",
    "uplinkMacAddress": null
  }'

# 2. Register Switch connected to Gateway
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{
    "deviceType": "SWITCH",
    "macAddress": "00:00:00:00:00:02",
    "uplinkMacAddress": "00:00:00:00:00:01"
  }'

# 3. Register Access Point connected to Switch
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{
    "deviceType": "ACCESS_POINT",
    "macAddress": "00:00:00:00:00:03",
    "uplinkMacAddress": "00:00:00:00:00:02"
  }'

# 4. Get network topology
curl http://localhost:8080/api/devices/topology
```

### Example 2: Complex Network

Create a network with multiple branches:

```
      Gateway
      /     \
 Switch1   Switch2
    |         |
   AP1       AP2
```

```bash
# Register Gateway
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{"deviceType": "GATEWAY", "macAddress": "00:00:00:00:00:01", "uplinkMacAddress": null}'

# Register Switch1
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{"deviceType": "SWITCH", "macAddress": "00:00:00:00:00:02", "uplinkMacAddress": "00:00:00:00:00:01"}'

# Register Switch2
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{"deviceType": "SWITCH", "macAddress": "00:00:00:00:00:05", "uplinkMacAddress": "00:00:00:00:00:01"}'

# Register AP1
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{"deviceType": "ACCESS_POINT", "macAddress": "00:00:00:00:00:03", "uplinkMacAddress": "00:00:00:00:00:02"}'

# Register AP2
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{"deviceType": "ACCESS_POINT", "macAddress": "00:00:00:00:00:06", "uplinkMacAddress": "00:00:00:00:00:05"}'

# Get all devices sorted by type
curl http://localhost:8080/api/devices

# Get topology from Switch2
curl http://localhost:8080/api/devices/topology/00:00:00:00:00:05
```

---

## Error Handling

The API provides detailed error responses for various scenarios:

### 400 Bad Request
- Invalid MAC address format
- Invalid uplink reference (device doesn't exist)
- Invalid device type
- Validation errors (missing required fields)

**Invalid MAC address:**
```json
{
  "timestamp": "2026-02-11T15:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid MAC address format: invalid-mac",
  "path": "/api/devices"
}
```

**Invalid device type:**
```json
{
  "timestamp": "2026-02-11T15:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid device type. Allowed values: GATEWAY, SWITCH, ACCESS_POINT",
  "path": "/api/devices"
}
```

### 404 Not Found
- Device not found

```json
{
  "timestamp": "2026-02-11T15:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Device with MAC address 00:11:22:33:44:55 not found",
  "path": "/api/devices/00:11:22:33:44:55"
}
```

### 409 Conflict
- Duplicate device (MAC address already exists)

```json
{
  "timestamp": "2026-02-11T15:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Device with MAC address 00:11:22:33:44:55 already exists",
  "path": "/api/devices"
}
```

---

## Running Tests

```bash
# Run all tests
mvn test
```

---

### Architecture
- **Layered Architecture:** Controller → Service → Repository
- **Separation of Concerns:** Clear separation between API layer (DTOs) and domain layer (Models)
- **Dependency Injection:** Spring's IoC container for loose coupling

### Data Storage
- **In-Memory Storage:** H2 database in dev profile, with initial sample data for development
- **Thread-Safe Operations:** Concurrent access handled by JPA/Hibernate

### Validation
- **MAC Address Format:** Supports both colon (`:`) and dash (`-`) separators
- **Uplink Validation:** Ensures uplink device exists before creating relationships
- **Duplicate Prevention:** Prevents registering devices with duplicate MAC addresses

### Topology Building
- **Tree Structure:** Recursive algorithm to build parent-child relationships
- **Multiple Roots:** Supports networks with multiple independent root devices
- **Subtree Queries:** Efficient topology retrieval from any starting point

### Error Handling
- **Global Exception Handler:** Centralized error handling with appropriate HTTP status codes
- **Custom Exceptions:** Domain-specific exceptions for better error clarity
- **Detailed Error Messages:** Helpful error messages for API consumers

---

## Technologies Used

- **Java 21**
- **Spring Boot 3.2.2** - Web framework
- **Spring Web** - REST API
- **Spring Validation** - Request validation
- **Lombok** - Reduces boilerplate code
- **Springdoc OpenAPI** - Swagger UI documentation
- **JUnit 5** - Unit testing
- **Spring Test** - Integration testing
- **Maven** - Build tool

---

## Author

Maciej Szybecki - Network Device API

---

## Notes

- The application uses in-memory storage, so all data is lost on restart
- MAC addresses are case-insensitive
- Devices can exist without uplink (root devices)
- The API supports building complex network topologies with multiple branches
