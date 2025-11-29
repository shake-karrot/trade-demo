# Data Model: Kafka 거래 이벤트 발행

**Date**: 2025-11-29
**Feature**: 001-kafka-trade-events

---

## Entities

### Trade (거래)

거래의 핵심 정보를 담는 도메인 엔티티.

| 필드 | 타입 | 설명 | 제약조건 |
|------|------|------|----------|
| id | UUID | 거래 고유 식별자 | PK, Not Null |
| amount | Long | 거래 금액 (원) | > 0 |
| status | TradeStatus | 거래 상태 | Not Null |
| createdAt | Instant | 생성 시간 | Not Null |
| completedAt | Instant? | 완료 시간 | Nullable |

### TradeStatus (거래 상태)

```kotlin
enum class TradeStatus {
    PENDING,    // 거래 생성됨, 완료 대기
    COMPLETED   // 거래 완료됨
}
```

### 상태 전이 규칙

```
[생성] → PENDING → COMPLETED → [종료]
                ↑
                └── 유일하게 허용되는 전이
```

- PENDING에서만 COMPLETED로 전이 가능
- COMPLETED에서 다른 상태로 전이 불가
- 잘못된 전이 시 `IllegalStateException` 발생

---

## Events

### TradeEvent (거래 이벤트)

Kafka로 발행되는 이벤트 메시지.

| 필드 | 타입 | 설명 |
|------|------|------|
| eventType | TradeEventType | 이벤트 유형 |
| tradeId | UUID | 관련 거래 ID |
| amount | Long | 거래 금액 |
| timestamp | Instant | 이벤트 발생 시간 |

### TradeEventType (이벤트 유형)

```kotlin
enum class TradeEventType {
    TRADE_CREATED,   // 거래 생성 이벤트
    TRADE_COMPLETED  // 거래 완료 이벤트
}
```

---

## Kafka Topic

| Topic 이름 | Key | Value | 파티션 전략 |
|------------|-----|-------|-------------|
| trade-events | tradeId (UUID) | TradeEvent (JSON) | Key 기반 파티셔닝 |

---

## Validation Rules

### 거래 생성 시
- `amount`는 반드시 양수 (> 0)
- `amount`가 0 이하면 `IllegalArgumentException` 발생

### 거래 완료 시
- 거래가 존재해야 함 (없으면 `TradeNotFoundException`)
- 상태가 PENDING이어야 함 (아니면 `IllegalStateException`)
