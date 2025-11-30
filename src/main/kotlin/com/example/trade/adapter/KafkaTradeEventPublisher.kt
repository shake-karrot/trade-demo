package com.example.trade.adapter

import com.example.trade.domain.TradeEvent
import com.example.trade.port.TradeEventPublisher
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

/**
 * Kafka를 통해 거래 이벤트를 발행하는 Adapter.
 *
 * TODO: 사용자가 Kafka 설정을 완료한 후 이 클래스를 활성화하세요.
 * 현재는 로깅만 수행하는 스텁 구현입니다.
 */
@Component
class KafkaTradeEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, TradeEvent>? = null
) : TradeEventPublisher {

    private val logger = LoggerFactory.getLogger(javaClass)

    companion object {
        const val TOPIC = "trade-events"
    }

    override fun publish(event: TradeEvent) {
        logger.info("이벤트 발행: {} - tradeId={}, amount={}", event.eventType, event.tradeId, event.amount)

        // TODO: Kafka 설정 완료 후 아래 코드 활성화
        // kafkaTemplate?.send(TOPIC, event.tradeId.toString(), event)
        //     ?.whenComplete { result, ex ->
        //         if (ex != null) {
        //             logger.error("Kafka 발행 실패: {}", ex.message, ex)
        //         } else {
        //             logger.debug("Kafka 발행 성공: offset={}", result.recordMetadata.offset())
        //         }
        //     }
    }
}
