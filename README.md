# Financial Transaction Processing Platform

A high-throughput, event-driven payment backend built with Java 17, Spring Boot 3, and Apache Kafka.
Processes **10,000+ transactions/day** with sub-200ms response times.

## Tech Stack
- **Java 17** + **Spring Boot 3**
- **Apache Kafka** — async event processing
- **Redis** — caching layer (60% latency reduction)
- **PostgreSQL** — persistent transaction storage
- **Spring Security + JWT** — auth & RBAC
- **Docker + Kubernetes (GKE)** — deployment
- **GCP** — cloud infrastructure

## Architecture
```
Client → API Gateway → Transaction Service → Kafka → Payment Processor
                                          ↓
                                     PostgreSQL + Redis
```

## Key Features
- Event-driven transaction processing via Kafka
- Redis caching for account balance reads
- JWT authentication with RBAC
- Kubernetes horizontal pod autoscaling
- Dead-letter queue for failed transactions
- Distributed tracing with GCP Monitoring

## Running Locally
```bash
docker-compose up -d
./mvnw spring-boot:run
```

## API Endpoints
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/v1/transactions | Submit transaction |
| GET | /api/v1/transactions/{id} | Get transaction status |
| GET | /api/v1/accounts/{id}/balance | Get cached balance |

## Performance
- 10,000+ transactions/day
- < 200ms average API response
- 60% reduction in DB reads via Redis cache
- Zero-downtime Kubernetes rolling deployments
