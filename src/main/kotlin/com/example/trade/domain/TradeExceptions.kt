package com.example.trade.domain

import java.util.UUID

class TradeNotFoundException(val tradeId: UUID) : RuntimeException("거래를 찾을 수 없습니다: $tradeId")
