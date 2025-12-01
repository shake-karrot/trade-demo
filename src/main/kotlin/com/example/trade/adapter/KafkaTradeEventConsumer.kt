package com.example.trade.adapter

import com.example.trade.domain.TradeEvent
import com.example.trade.domain.TradeEventType
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class KafkaTradeEventConsumer {

    private val logger = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = [TOPIC.TRADE_EVENT],
        groupId = "kafka-trade-event-consumer",
    )
    fun processMessage(record: ConsumerRecord<String, TradeEvent>) {
        logger.info("Received event: ${record.value()}")

        when(record.value().eventType) {
            TradeEventType.TRADE_CREATED -> {
                logger.info("Received trade created ${record.value().tradeId}")
            }
            TradeEventType.TRADE_COMPLETED-> {
                logger.info("Received trade completed ${record.value().tradeId}")
            }
        }
    }
}