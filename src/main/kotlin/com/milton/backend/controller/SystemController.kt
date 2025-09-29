package com.milton.backend.controller

import com.milton.backend.dto.*
import com.milton.backend.service.GarageService
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * Controller para status do sistema e operações administrativas
 */
@RestController
class SystemController(
    private val garageService: GarageService
) {
    private val logger = LoggerFactory.getLogger(SystemController::class.java)
    
    /**
     * Endpoint para verificar status do sistema
     */
    @GetMapping("/status")
    fun getStatus(): ResponseEntity<SystemStatusDto> {
        return try {
            val status = SystemStatusDto()
            ResponseEntity.ok(status)
        } catch (e: Exception) {
            logger.error("Erro ao obter status", e)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                SystemStatusDto(status = "ERROR")
            )
        }
    }
    
    /**
     * Endpoint para recarregar dados da garagem
     */
    @PostMapping("/reload-garage")
    fun reloadGarageData(): ResponseEntity<Any> {
        return try {
            val success = garageService.loadGarageData()
            
            if (success) {
                ResponseEntity.ok(
                    SuccessResponseDto(message = "Dados da garagem recarregados com sucesso")
                )
            } else {
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    ErrorResponseDto(
                        error = "RELOAD_FAILED",
                        message = "Falha ao recarregar dados da garagem"
                    )
                )
            }
        } catch (e: Exception) {
            logger.error("Erro ao recarregar dados da garagem", e)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ErrorResponseDto(
                    error = "INTERNAL_ERROR",
                    message = "Erro interno do servidor: ${e.message}"
                )
            )
        }
    }
    
    @GetMapping("/health")
    fun health(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "UP",
            "service" to "parking-management"
        ))
    }
}
    
    @GetMapping("/test-simulator")
    fun testSimulator(): ResponseEntity<Any> {
        return try {
            val isConnected = garageService.testSimulatorConnection()
            
            if (isConnected) {
                ResponseEntity.ok(mapOf(
                    "status" to "CONNECTED",
                    "message" to "Simulador da garagem está funcionando",
                    "simulator_url" to "http://localhost:3000"
                ))
            } else {
                ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(mapOf(
                    "status" to "DISCONNECTED", 
                    "message" to "Simulador da garagem não está disponível",
                    "simulator_url" to "http://localhost:3000"
                ))
            }
        } catch (e: Exception) {
            logger.error("Erro ao testar simulador", e)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ErrorResponseDto(
                    error = "SIMULATOR_TEST_ERROR",
                    message = "Erro ao testar simulador: ${e.message}"
                )
            )
        }
    }
