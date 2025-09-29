package com.milton.backend.service

import com.milton.backend.model.*
import java.math.BigDecimal

class GarageServiceMock {
    
    /**
     * Cria dados mock da garagem para testes
     */
    fun createMockGarageData(): GarageResponse {
        val sectors = listOf(
            Sector(
                sector = "A",
                basePrice = BigDecimal("10.00"),
                maxCapacity = 100
            ),
            Sector(
                sector = "B",
                basePrice = BigDecimal("8.00"),
                maxCapacity = 50
            )
        )
        
        val spots = mutableListOf<Spot>()
        
        // Gera vagas para o setor A (IDs 1-100)
        for (i in 1..100) {
            spots.add(
                Spot(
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
                Spot(
                    id = i,
                    sector = "B",
                    lat = -23.562000 + (Math.random() - 0.5) * 0.001,
                    lng = -46.656000 + (Math.random() - 0.5) * 0.001,
                    isOccupied = false
                )
            )
        }
        
        return GarageResponse(
            garage = sectors,
            spots = spots
        )
    }
}
