package com.milton.backend.service

import com.milton.backend.dto.*
import com.milton.backend.entity.Parking
import com.milton.backend.repository.*
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Serviço para gerenciamento do estacionamento
 */
@Service
@Transactional
class ParkingService(
    private val parkingRepository: ParkingRepository,
    private val sectorRepository: SectorRepository,
    private val spotRepository: SpotRepository,
    private val revenueRepository: RevenueRepository
) {
    private val logger = LoggerFactory.getLogger(ParkingService::class.java)
    
    /**
     * Processa evento de entrada de veículo
     */
    fun processEntry(event: EntryEventDto): Boolean {
        logger.info("Processando entrada do veículo: ${event.licensePlate}")
        
        // Verifica se o veículo já está estacionado
        val existingParking = parkingRepository.findByLicensePlateAndIsActiveTrue(event.licensePlate)
        if (existingParking != null) {
            logger.warn("Veículo ${event.licensePlate} já está estacionado")
            return false
        }
        
        // Busca uma vaga disponível (por simplicidade, sempre no setor A)
        val availableSpot = spotRepository.findFirstBySectorAndIsOccupiedFalse("A")
        if (availableSpot == null) {
            logger.warn("Não há vagas disponíveis no setor A")
            return false
        }
        
        // Verifica ocupação e calcula ajuste de preço
        val occupancy = getSectorOccupancy("A")
        if (occupancy.isFull()) {
            logger.warn("Setor A está lotado")
            return false
        }
        
        val priceAdjustment = calculatePriceAdjustment(occupancy.occupancyPercentage)
        
        // Marca a vaga como ocupada
        spotRepository.markAsOccupied(availableSpot.id)
        
        // Salva o registro de estacionamento
        val parking = Parking(
            licensePlate = event.licensePlate,
            spotId = availableSpot.id,
            sector = availableSpot.sector,
            entryTime = event.entryTime,
            priceAdjustment = priceAdjustment
        )
        
        parkingRepository.save(parking)
        
        logger.info("Entrada processada com sucesso para o veículo: ${event.licensePlate}")
        return true
    }
    
    /**
     * Processa evento de saída de veículo
     */
    fun processExit(event: ExitEventDto): Boolean {
        logger.info("Processando saída do veículo: ${event.licensePlate}")
        
        // Busca o registro de estacionamento ativo
        val parking = parkingRepository.findByLicensePlateAndIsActiveTrue(event.licensePlate)
        if (parking == null) {
            logger.warn("Não foi encontrado registro ativo para o veículo: ${event.licensePlate}")
            return false
        }
        
        // Calcula o valor a ser cobrado
        val amount = calculateParkingAmount(parking, event.exitTime)
        
        // Atualiza o registro com saída e valor
        parkingRepository.updateParkingExit(parking.id, event.exitTime, amount)
        
        // Libera a vaga
        spotRepository.markAsAvailable(parking.spotId)
        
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
        val sector = sectorRepository.findBySector(parking.sector)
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
     * Calcula a ocupação de um setor
     */
    fun getSectorOccupancy(sectorName: String): SectorOccupancyDto {
        val totalSpots = spotRepository.countBySector(sectorName)
        val occupiedSpots = spotRepository.countBySectorAndIsOccupiedTrue(sectorName)
        
        val occupancyPercentage = if (totalSpots > 0) {
            (occupiedSpots.toDouble() / totalSpots.toDouble()) * 100
        } else 0.0
        
        return SectorOccupancyDto(
            sector = sectorName,
            occupiedSpots = occupiedSpots.toInt(),
            totalSpots = totalSpots.toInt(),
            occupancyPercentage = occupancyPercentage
        )
    }
    
    /**
     * Busca a receita de um setor em uma data específica
     */
    @Transactional(readOnly = true)
    fun getRevenue(sector: String, date: LocalDate): RevenueResponseDto {
        val revenue = revenueRepository.findBySectorAndDate(sector, date)
        
        return RevenueResponseDto(
            amount = revenue?.amount ?: BigDecimal.ZERO,
            currency = revenue?.currency ?: "BRL",
            timestamp = LocalDateTime.now()
        )
    }
}
