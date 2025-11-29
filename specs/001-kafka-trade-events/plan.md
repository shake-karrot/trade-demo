# Implementation Plan: Kafka 거래 이벤트 발행

**Branch**: `001-kafka-trade-events` | **Date**: 2025-11-29 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-kafka-trade-events/spec.md`

## Summary

거래 생성 및 완료 기능의 UseCase 뼈대를 구현한다. 사용자가 거래를 생성하면 PENDING 상태로 저장하고 TRADE_CREATED 이벤트를 발행하며, 거래 완료 시 COMPLETED로 상태 전이 후 TRADE_COMPLETED 이벤트를 발행한다. Kafka 관련 실제 구현(Producer 설정 등)은 사용자가 담당하고, 이 계획은 UseCase 인터페이스와 도메인 로직에 집중한다.

## Technical Context

**Language/Version**: Kotlin 1.9+
**Primary Dependencies**: Spring Boot 3.x, Spring Kafka
**Storage**: In-memory (HashMap 또는 ConcurrentHashMap)
**Testing**: JUnit 5, MockK
**Target Platform**: JVM (Spring Boot Application)
**Project Type**: Single project
**Performance Goals**: N/A (학습/예시 목적)
**Constraints**: 없음 (간단한 예시)
**Scale/Scope**: 단일 서비스, 2개 API 엔드포인트

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Constitution이 아직 정의되지 않음 (템플릿 상태). 기본 원칙 적용:
- [x] 간단하게 시작 (YAGNI)
- [x] 테스트 가능한 구조
- [x] 명확한 책임 분리 (UseCase, Domain, Infrastructure)

## Project Structure

### Documentation (this feature)

```text
specs/001-kafka-trade-events/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks command)
```

### Source Code (repository root)

```text
src/
├── main/
│   └── kotlin/
│       └── com/example/trade/
│           ├── TradeApplication.kt
│           ├── domain/
│           │   ├── Trade.kt
│           │   ├── TradeStatus.kt
│           │   └── TradeEvent.kt
│           ├── usecase/
│           │   ├── CreateTradeUseCase.kt
│           │   └── CompleteTradeUseCase.kt
│           ├── port/
│           │   ├── TradeRepository.kt
│           │   └── TradeEventPublisher.kt
│           ├── adapter/
│           │   ├── InMemoryTradeRepository.kt
│           │   └── KafkaTradeEventPublisher.kt
│           └── api/
│               └── TradeController.kt
└── test/
    └── kotlin/
        └── com/example/trade/
            ├── usecase/
            │   ├── CreateTradeUseCaseTest.kt
            │   └── CompleteTradeUseCaseTest.kt
            └── api/
                └── TradeControllerTest.kt
```

**Structure Decision**: Hexagonal Architecture (Ports & Adapters) 패턴을 간소화하여 적용. UseCase가 Port 인터페이스에 의존하고, Adapter가 실제 구현을 담당. Kafka 구현은 사용자가 KafkaTradeEventPublisher를 완성함.

## Complexity Tracking

> 복잡도 위반 없음 - 간단한 예시 프로젝트
