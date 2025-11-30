package com.example.trade.usecase

import com.example.trade.domain.Trade
import com.example.trade.domain.TradeEvent
import com.example.trade.domain.TradeNotFoundException
import com.example.trade.port.TradeEventPublisher
import com.example.trade.port.TradeRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class CompleteTradeUseCase(
    private val tradeRepository: TradeRepository,
    private val eventPublisher: TradeEventPublisher
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun execute(tradeId: UUID): Trade {
        logger.info("거래 완료 시작: tradeId={}", tradeId)

        val trade = tradeRepository.findById(tradeId)
            ?: throw TradeNotFoundException(tradeId)

        // 상태 전이 검증은 Trade.complete() 내부에서 수행됨
        val completedTrade = trade.complete()
        val savedTrade = tradeRepository.save(completedTrade)

        val event = TradeEvent.completed(savedTrade)
        eventPublisher.publish(event)

        logger.info("거래 완료 처리됨: tradeId={}", savedTrade.id)
        return savedTrade
    }
}
