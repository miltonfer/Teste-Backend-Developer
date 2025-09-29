package com.milton.backend.routes

import com.milton.backend.model.*
import com.milton.backend.service.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.slf4j.LoggerFactory

fun Application.configureRevenueRoutes() {
    val logger = LoggerFactory.getLogger("RevenueRoutes")
    val parkingServiceExit = ParkingServiceExit()
    
    routing {
        // Consulta de receita por setor e data
        get("/revenue") {
            try {
                val request = call.receive<RevenueRequest>()
                logger.info("Consulta de receita para setor: ${request.sector}, data: ${request.date}")
                
                val revenue = parkingServiceExit.getRevenue(request.sector, request.date)
                call.respond(HttpStatusCode.OK, revenue)
            } catch (e: Exception) {
                logger.error("Erro ao consultar receita", e)
                call.respond(HttpStatusCode.InternalServerError, "Erro ao consultar receita")
            }
        }
        
        // Endpoint para debug - status do sistema
        get("/status") {
            try {
                call.respond(HttpStatusCode.OK, mapOf(
                    "status" to "OK",
                    "service" to "Parking Management System",
                    "version" to "1.0.0"
                ))
            } catch (e: Exception) {
                logger.error("Erro ao obter status", e)
                call.respond(HttpStatusCode.InternalServerError, "Erro interno")
            }
        }
        
        // Endpoint para recarregar dados da garagem
        post("/reload-garage") {
            try {
                val garageService = GarageService()
                val success = garageService.loadGarageData()
                
                if (success) {
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Dados da garagem recarregados com sucesso"))
                } else {
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Falha ao recarregar dados da garagem"))
                }
            } catch (e: Exception) {
                logger.error("Erro ao recarregar dados da garagem", e)
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Erro interno do servidor"))
            }
        }
    }
}
