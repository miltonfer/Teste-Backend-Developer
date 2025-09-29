package com.milton.backend.service

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.milton.backend.dto.*
import com.milton.backend.entity.Sector
import com.milton.backend.entity.Spot
import com.milton.backend.repository.SectorRepository
import com.milton.backend.repository.SpotRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * Serviço para integração com o simulador da garagem
 */
@Service
@Transactional
class GarageService(
    private val sectorRepository: SectorRepository,
    private val spotRepository: SpotRepository
) {
    private val logger = LoggerFactory.getLogger(GarageService::class.java)
    private val httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build()
    private val objectMapper = jacksonObjectMapper()
    
    @Value("\${garage.simulator.url:http://localhost:3000}")
    private lateinit var simulatorUrl: String
    
    /**
     * Busca dados da garagem do simulador e salva no banco
     */
    fun loadGarageData(): Boolean {
        return try {
            logger.info("Buscando dados da garagem do simulador em: $simulatorUrl/garage")
            
            // Tenta buscar do simulador real primeiro
            val garageData = fetchGarageDataFromSimulator()
            
            if (garageData != null) {
                logger.info("Dados obtidos do simulador da garagem")
                // Converte DTOs para entidades e salva no banco de dados
                saveSectors(garageData.garage)
                saveSpots(garageData.spots)
                
                logger.info("Dados da garagem carregados com sucesso do simulador")
                logger.info("Setores: ${garageData.garage.size}")
                logger.info("Vagas: ${garageData.spots.size}")
                true
            } else {
                logger.warn("Simulador não disponível, usando dados mock")
                // Fallback para dados mock se simulador não estiver disponível
                val mockData = createMockGarageData()
                saveSectors(mockData.garage)
                saveSpots(mockData.spots)
                
                logger.info("Dados mock da garagem carregados")
                logger.info("Setores: ${mockData.garage.size}")
                logger.info("Vagas: ${mockData.spots.size}")
                true
            }
        } catch (e: Exception) {
            logger.error("Erro ao carregar dados da garagem", e)
            false
        }
    }
    
    /**
     * Busca dados da garagem do simulador
     */
    private fun fetchGarageDataFromSimulator(): GarageResponseDto? {
        return try {
            val request = HttpRequest.newBuilder()
                .uri(URI.create("$simulatorUrl/garage"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build()
            
            logger.debug("Fazendo requisição para: $simulatorUrl/garage")
            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            
            logger.debug("Response status: ${response.statusCode()}")
            logger.debug("Response body: ${response.body()}")
            
            if (response.statusCode() == 200) {
                val garageResponse = objectMapper.readValue(response.body(), GarageResponseDto::class.java)
                logger.info("Dados obtidos do simulador com sucesso")
                garageResponse
            } else {
                logger.error("Erro ao buscar dados da garagem: HTTP ${response.statusCode()}")
                logger.error("Response body: ${response.body()}")
                null
            }
        } catch (e: Exception) {
            logger.error("Erro na requisição para o simulador: ${e.message}", e)
            null
        }
    }
    
    /**
     * Salva setores no banco de dados
     */
    private fun saveSectors(sectorDtos: List<SectorDto>) {
        sectorDtos.forEach { dto ->
            val existingSector = sectorRepository.findBySector(dto.sector)
            if (existingSector == null) {
                val sector = Sector(
                    sector = dto.sector,
                    basePrice = dto.basePrice,
                    maxCapacity = dto.maxCapacity
                )
                sectorRepository.save(sector)
                logger.debug("Setor salvo: ${dto.sector}")
            } else {
                logger.debug("Setor já existe: ${dto.sector}")
            }
        }
    }
    
    /**
     * Salva vagas no banco de dados
     */
    private fun saveSpots(spotDtos: List<SpotDto>) {
        spotDtos.forEach { dto ->
            val existingSpot = spotRepository.findById(dto.id)
            if (existingSpot.isEmpty) {
                val spot = Spot(
                    id = dto.id,
                    sector = dto.sector,
                    lat = dto.lat,
                    lng = dto.lng,
                    isOccupied = dto.occupied  // Usar o campo 'occupied' do simulador
                )
                spotRepository.save(spot)
                logger.debug("Vaga salva: ID ${dto.id}, Setor ${dto.sector}, Ocupada: ${dto.occupied}")
            } else {
                // Atualizar status de ocupação se a vaga já existe
                val existingSpotEntity = existingSpot.get()
                if (existingSpotEntity.isOccupied != dto.occupied) {
                    spotRepository.save(existingSpotEntity.copy(isOccupied = dto.occupied))
                    logger.debug("Status da vaga atualizado: ID ${dto.id}, Ocupada: ${dto.occupied}")
                }
            }
        }
    }
    
    /**
     * Cria dados mock da garagem para fallback/testes
     */
    private fun createMockGarageData(): GarageResponseDto {
        logger.info("Criando dados mock da garagem")
        
        val sectors = listOf(
            SectorDto(
                sector = "A",
                basePrice = BigDecimal("10.00"),
                maxCapacity = 100
            ),
            SectorDto(
                sector = "B",
                basePrice = BigDecimal("8.00"),
                maxCapacity = 50
            )
        )
        
        val spots = mutableListOf<SpotDto>()
        
        // Gera vagas para o setor A (IDs 1-100)
        for (i in 1..100) {
            spots.add(
                SpotDto(
                    id = i,
                    sector = "A",
                    lat = -23.561684 + (Math.random() - 0.5) * 0.001,
                    lng = -46.655981 + (Math.random() - 0.5) * 0.001,
                    isOccupied = false
                )
            )
        }
        
        // Gera vagas para o setor B (IDs 101-150)
        for (i in 101..150) {
            spots.add(
                SpotDto(
                    id = i,
                    sector = "B",
                    lat = -23.562000 + (Math.random() - 0.5) * 0.001,
                    lng = -46.656000 + (Math.random() - 0.5) * 0.001,
                    isOccupied = false
                )
            )
        }
        
        return GarageResponseDto(
            garage = sectors,
            spots = spots
        )
    }
    
    /**
     * Testa conectividade com o simulador
     */
    fun testSimulatorConnection(): Boolean {
        return try {
            val request = HttpRequest.newBuilder()
                .uri(URI.create("$simulatorUrl/garage"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build()
                
            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            val isConnected = response.statusCode() == 200
            
            if (isConnected) {
                logger.info("Conectividade com simulador OK - Status: ${response.statusCode()}")
            } else {
                logger.warn("Simulador retornou status: ${response.statusCode()}")
            }
            
            isConnected
        } catch (e: Exception) {
            logger.warn("Simulador não disponível: ${e.message}")
            false
        }
    }
}
