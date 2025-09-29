package com.milton.backend.controller

import com.milton.backend.dto.*
import com.milton.backend.service.ParkingService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * Controller para consultas de receita
 */
@RestController
@RequestMapping("/revenue")
class RevenueController(
    private val parkingService: ParkingService
) {
    private val logger = LoggerFactory.getLogger(RevenueController::class.java)
    
    /**
     * Endpoint para consultar receita por setor e data
     */
    @GetMapping
    fun getRevenue(@Valid @RequestBody request: RevenueRequestDto): ResponseEntity<Any> {
        return try {
            logger.info("Consulta de receita para setor: ${request.sector}, data: ${request.date}")
            
            val revenue = parkingService.getRevenue(request.sector, request.date)
            ResponseEntity.ok(revenue)
            
        } catch (e: Exception) {
            logger.error("Erro ao consultar receita", e)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ErrorResponseDto(
                    error = "REVENUE_QUERY_ERROR",
                    message = "Erro ao consultar receita: ${e.message}"
                )
            )
        }
    }
}
