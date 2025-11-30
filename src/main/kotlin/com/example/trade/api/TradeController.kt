package com.example.trade.api

import com.example.trade.usecase.CompleteTradeUseCase
import com.example.trade.usecase.CreateTradeUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/trades")
class TradeController(
    private val createTradeUseCase: CreateTradeUseCase,
    private val completeTradeUseCase: CompleteTradeUseCase
) {

    @PostMapping
    fun createTrade(@RequestBody request: CreateTradeRequest): ResponseEntity<TradeResponse> {
        val trade = createTradeUseCase.execute(request.amount)
        return ResponseEntity.status(HttpStatus.CREATED).body(TradeResponse.from(trade))
    }

    @PostMapping("/{id}/complete")
    fun completeTrade(@PathVariable id: UUID): ResponseEntity<TradeResponse> {
        val trade = completeTradeUseCase.execute(id)
        return ResponseEntity.ok(TradeResponse.from(trade))
    }
}
