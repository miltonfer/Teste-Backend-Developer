package com.milton.backend.routes

import com.milton.backend.model.*
import com.milton.backend.service.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.slf4j.LoggerFactory

fun Application.configureRoutes() {
    val logger = LoggerFactory.getLogger("Routes")
    val parkingService = ParkingService()
    val parkingServiceExit = ParkingServiceExit()
    val garageService = GarageService()
    val garageServiceMock = GarageServiceMock()
    
    // Carrega dados da garagem na inicialização
    garageService.loadGarageData()
    
    routing {
        // Webhook para eventos de entrada, estacionamento e saída
        post("/webhook") {
            try {
                val body = call.receiveText()
                logger.info("Webhook recebido: $body")
                
                // Parse do JSON para determinar o tipo de evento
                when {
                    body.contains("\"event_type\":\"ENTRY\"") -> {
                        val event = call.receive<EntryEvent>()
                        val success = parkingService.processEntry(event)
                        if (success) {
                            call.respond(HttpStatusCode.OK)
                        } else {
                            call.respond(HttpStatusCode.BadRequest, "Falha ao processar entrada")
                        }
                    }
                    body.contains("\"event_type\":\"PARKED\"") -> {
                        val event = call.receive<ParkedEvent>()
                        logger.info("Veículo ${event.licensePlate} estacionado em lat: ${event.lat}, lng: ${event.lng}")
                        call.respond(HttpStatusCode.OK)
                    }
                    body.contains("\"event_type\":\"EXIT\"") -> {
                        val event = call.receive<ExitEvent>()
                        val success = parkingServiceExit.processExit(event)
                        if (success) {
                            call.respond(HttpStatusCode.OK)
                        } else {
                            call.respond(HttpStatusCode.BadRequest, "Falha ao processar saída")
                        }
                    }
                    else -> {
                        logger.warn("Tipo de evento não reconhecido")
                        call.respond(HttpStatusCode.BadRequest, "Tipo de evento não reconhecido")
                    }
                }
            } catch (e: Exception) {
                logger.error("Erro ao processar webhook", e)
                call.respond(HttpStatusCode.InternalServerError, "Erro interno do servidor")
            }
        }
