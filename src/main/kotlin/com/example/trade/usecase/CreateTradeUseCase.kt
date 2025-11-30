package com.example.trade.usecase

import com.example.trade.domain.Trade
import com.example.trade.domain.TradeEvent
import com.example.trade.port.TradeEventPublisher
import com.example.trade.port.TradeRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class CreateTradeUseCase(
    private val tradeRepository: TradeRepository,
    private val eventPublisher: TradeEventPublisher
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun execute(amount: Long): Trade {
        logger.info("거래 생성 시작: amount={}", amount)

        // 금액 유효성 검사는 Trade.create() 내부에서 수행됨
        val trade = Trade.create(amount)
        val savedTrade = tradeRepository.save(trade)

        val event = TradeEvent.created(savedTrade)
        eventPublisher.publish(event)

        logger.info("거래 생성 완료: tradeId={}", savedTrade.id)
        return savedTrade
    }
}
