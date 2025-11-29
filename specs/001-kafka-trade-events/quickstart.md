# Quickstart: Kafka 거래 이벤트 발행

이 문서는 거래 이벤트 기능을 빠르게 실행하고 테스트하는 방법을 설명한다.

---

## Prerequisites

- JDK 17+
- Gradle 8.x (또는 Gradle Wrapper 사용)
- Kafka 실행 환경 (Docker 권장)

---

## 1. Kafka 실행

```bash
# Docker Compose로 Kafka 실행
docker-compose up -d kafka zookeeper
```

또는 단독 실행:

```bash
docker run -d --name kafka \
  -p 9092:9092 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
  confluentinc/cp-kafka:latest
```

---

## 2. 애플리케이션 실행

```bash
./gradlew bootRun
```

서버가 `http://localhost:8080`에서 실행된다.

---

## 3. API 테스트

### 거래 생성

```bash
curl -X POST http://localhost:8080/trades \
  -H "Content-Type: application/json" \
  -d '{"amount": 10000}'
```

응답 예시:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "amount": 10000,
  "status": "PENDING",
  "createdAt": "2025-11-29T10:30:00Z",
  "completedAt": null
}
```

### 거래 완료

```bash
curl -X POST http://localhost:8080/trades/{id}/complete
```

응답 예시:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "amount": 10000,
  "status": "COMPLETED",
  "createdAt": "2025-11-29T10:30:00Z",
  "completedAt": "2025-11-29T10:35:00Z"
}
```

---

## 4. Kafka 이벤트 확인

```bash
# trade-events 토픽 메시지 확인
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic trade-events \
  --from-beginning
```

---

## 5. 테스트 실행

```bash
./gradlew test
```

---

## 주요 파일

| 파일 | 설명 |
|------|------|
| `TradeController.kt` | REST API 엔드포인트 |
| `CreateTradeUseCase.kt` | 거래 생성 비즈니스 로직 |
| `CompleteTradeUseCase.kt` | 거래 완료 비즈니스 로직 |
| `TradeEventPublisher.kt` | Kafka 이벤트 발행 인터페이스 |
| `KafkaTradeEventPublisher.kt` | Kafka 구현 (사용자 구현) |
