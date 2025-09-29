package com.milton.backend.service

import com.milton.backend.model.*
import com.milton.backend.repository.ParkingRepository
import com.milton.backend.repository.RevenueRepository
import com.milton.backend.repository.SectorRepository
import org.slf4j.LoggerFactory
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

class ParkingServiceExit {
    private val logger = LoggerFactory.getLogger(ParkingService::class.java)
    private val parkingRepository = ParkingRepository()
    private val sectorRepository = SectorRepository()
    private val revenueRepository = RevenueRepository()
    
    /**
     * Processa evento de saída de veículo
     */
    fun processExit(event: ExitEvent): Boolean {
        logger.info("Processando saída do veículo: ${event.licensePlate}")
        
        // Busca o registro de estacionamento ativo
        val parking = parkingRepository.findActiveParkingByLicensePlate(event.licensePlate)
        if (parking == null) {
            logger.warn("Não foi encontrado registro ativo para o veículo: ${event.licensePlate}")
            return false
        }
        
        // Calcula o valor a ser cobrado
        val amount = calculateParkingAmount(parking, event.exitTime)
        
        // Atualiza o registro com saída e valor
        parkingRepository.updateParking(parking.id, event.exitTime, amount)
        
        // Libera a vaga
        sectorRepository.markSpotAsAvailable(parking.spotId)
        
        // Adiciona à receita do dia
        if (amount > BigDecimal.ZERO) {
            revenueRepository.addRevenue(parking.sector, event.exitTime.toLocalDate(), amount)
        }
        
        logger.info("Saída processada com sucesso para o veículo: ${event.licensePlate}. Valor: R$ $amount")
        return true
    }
    
    /**
     * Calcula o valor a ser cobrado pelo estacionamento
     */
    private fun calculateParkingAmount(parking: Parking, exitTime: LocalDateTime): BigDecimal {
        val duration = Duration.between(parking.entryTime, exitTime)
        val minutes = duration.toMinutes()
        
        // Primeiros 30 minutos são grátis
        if (minutes <= 30) {
            return BigDecimal.ZERO
        }
        
        // Busca o preço base do setor
        val sector = sectorRepository.findSectorByName(parking.sector)
        if (sector == null) {
            logger.error("Setor não encontrado: ${parking.sector}")
            return BigDecimal.ZERO
        }
        
        // Calcula horas (arredonda para cima)
        val hours = Math.ceil((minutes - 30).toDouble() / 60.0).toBigDecimal()
        
        // Aplica o preço base e o ajuste de preço dinâmico
        val baseAmount = sector.basePrice.multiply(hours)
        val finalAmount = baseAmount.multiply(parking.priceAdjustment)
        
        return finalAmount.setScale(2, RoundingMode.HALF_UP)
    }
    
    /**
     * Calcula o ajuste de preço baseado na ocupação
     */
    private fun calculatePriceAdjustment(occupancyPercentage: Double): BigDecimal {
        return when {
            occupancyPercentage < 25.0 -> BigDecimal("0.90") // 10% desconto
            occupancyPercentage < 50.0 -> BigDecimal("1.00") // sem ajuste
            occupancyPercentage < 75.0 -> BigDecimal("1.10") // 10% aumento
            else -> BigDecimal("1.25") // 25% aumento
        }
    }
    
    /**
     * Busca a receita de um setor em uma data específica
     */
    fun getRevenue(sector: String, date: LocalDate): RevenueResponse {
        return revenueRepository.getRevenue(sector, date)
    }
}
