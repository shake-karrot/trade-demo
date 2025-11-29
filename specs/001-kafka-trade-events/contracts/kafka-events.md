# Kafka Events Contract

**Topic**: `trade-events`

---

## TRADE_CREATED

거래가 생성되었을 때 발행되는 이벤트.

### Message Format

```json
{
  "eventType": "TRADE_CREATED",
  "tradeId": "550e8400-e29b-41d4-a716-446655440000",
  "amount": 10000,
  "timestamp": "2025-11-29T10:30:00Z"
}
```

### Fields

| 필드 | 타입 | 설명 |
|------|------|------|
| eventType | String | 항상 `"TRADE_CREATED"` |
| tradeId | UUID (String) | 생성된 거래 ID |
| amount | Long | 거래 금액 (원) |
| timestamp | ISO-8601 DateTime | 이벤트 발생 시간 |

---

## TRADE_COMPLETED

거래가 완료되었을 때 발행되는 이벤트.

### Message Format

```json
{
  "eventType": "TRADE_COMPLETED",
  "tradeId": "550e8400-e29b-41d4-a716-446655440000",
  "amount": 10000,
  "timestamp": "2025-11-29T10:35:00Z"
}
```

### Fields

| 필드 | 타입 | 설명 |
|------|------|------|
| eventType | String | 항상 `"TRADE_COMPLETED"` |
| tradeId | UUID (String) | 완료된 거래 ID |
| amount | Long | 거래 금액 (원) |
| timestamp | ISO-8601 DateTime | 이벤트 발생 시간 |

---

## Serialization

- **Format**: JSON
- **Encoding**: UTF-8
- **Key**: `tradeId` (String, UUID format)
- **Value**: Event JSON object

---

## Consumer Notes

포인트 정산 서비스 (3번 기능, 현재 범위 외):
- `eventType == "TRADE_COMPLETED"` 인 이벤트만 처리
- `amount * 0.01` 로 포인트 계산
