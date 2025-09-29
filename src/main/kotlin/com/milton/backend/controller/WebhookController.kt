package com.milton.backend.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.milton.backend.dto.*
import com.milton.backend.service.ParkingService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * Controller para receber eventos do webhook
 */
@RestController
@RequestMapping("/webhook")
class WebhookController(
    private val parkingService: ParkingService,
    private val objectMapper: ObjectMapper
) {
    private val logger = LoggerFactory.getLogger(WebhookController::class.java)
    
    @PostMapping
    fun receiveEvent(@RequestBody rawPayload: String): ResponseEntity<Any> {
        return try {
            logger.info("Webhook recebido: $rawPayload")
            
            when {
                rawPayload.contains("\"event_type\":\"ENTRY\"") -> {
                    val event = objectMapper.readValue(rawPayload, EntryEventDto::class.java)
                    processEntryEvent(event)
                }
                rawPayload.contains("\"event_type\":\"PARKED\"") -> {
                    val event = objectMapper.readValue(rawPayload, ParkedEventDto::class.java)
                    processParkedEvent(event)
                }
                rawPayload.contains("\"event_type\":\"EXIT\"") -> {
                    val event = objectMapper.readValue(rawPayload, ExitEventDto::class.java)
                    processExitEvent(event)
                }
                else -> {
                    logger.warn("Tipo de evento não reconhecido")
                    ResponseEntity.badRequest().body(
                        ErrorResponseDto(
                            error = "INVALID_EVENT_TYPE",
                            message = "Tipo de evento não reconhecido"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            logger.error("Erro ao processar webhook", e)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ErrorResponseDto(
                    error = "INTERNAL_ERROR",
                    message = "Erro interno do servidor: ${e.message}"
                )
            )
        }
    }
    
    private fun processEntryEvent(event: EntryEventDto): ResponseEntity<Any> {
        val success = parkingService.processEntry(event)
        return if (success) {
            ResponseEntity.ok().build()
        } else {
            ResponseEntity.badRequest().body(
                ErrorResponseDto(
                    error = "ENTRY_FAILED",
                    message = "Falha ao processar entrada do veículo ${event.licensePlate}"
                )
            )
        }
    }
    
    private fun processParkedEvent(event: ParkedEventDto): ResponseEntity<Any> {
        logger.info("Veículo ${event.licensePlate} estacionado em lat: ${event.lat}, lng: ${event.lng}")
        return ResponseEntity.ok().build()
    }
    
    private fun processExitEvent(event: ExitEventDto): ResponseEntity<Any> {
        val success = parkingService.processExit(event)
        return if (success) {
            ResponseEntity.ok().build()
        } else {
            ResponseEntity.badRequest().body(
                ErrorResponseDto(
                    error = "EXIT_FAILED",
                    message = "Falha ao processar saída do veículo ${event.licensePlate}"
                )
            )
        }
    }
}
