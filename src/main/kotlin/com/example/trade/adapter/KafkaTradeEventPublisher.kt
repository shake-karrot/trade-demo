package com.example.trade.adapter

import com.example.trade.domain.TradeEvent
import com.example.trade.port.TradeEventPublisher
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

/**
 * Kafka를 통해 거래 이벤트를 발행하는 Adapter.
 *
 */
@Component
class KafkaTradeEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, TradeEvent>
) : TradeEventPublisher {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun publish(event: TradeEvent) {
        logger.info("이벤트 발행: {} - tradeId={}, amount={}", event.eventType, event.tradeId, event.amount)

         kafkaTemplate.send(TOPIC.TRADE_EVENT, event.tradeId.toString(), event)
             .whenComplete { result, ex ->
                 if (ex != null) {
                     logger.error("Kafka 발행 실패: {}", ex.message, ex)
                 } else {
                     logger.debug("Kafka 발행 성공: offset={}", result.recordMetadata.offset())
                 }
             }
    }
}
