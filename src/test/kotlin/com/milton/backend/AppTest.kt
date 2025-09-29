package com.milton.backend

import com.milton.backend.dto.*
import com.milton.backend.entity.*
import com.milton.backend.service.*
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import kotlin.test.*
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Testes unitários básicos
 */
@SpringBootTest
@ActiveProfiles("test")
class ParkingManagementApplicationTests {

    @Test
    fun `context loads`() {
        // Verifica se o contexto carregou corretamente
    }

    @Test
    fun `test sector entity creation`() {
        val sector = Sector(
            sector = "A",
            basePrice = BigDecimal("10.00"),
            maxCapacity = 100
        )
        
        assertEquals("A", sector.sector)
        assertEquals(BigDecimal("10.00"), sector.basePrice)
        assertEquals(100, sector.maxCapacity)
    }

    @Test
    fun `test spot entity creation`() {
        val spot = Spot(
            id = 1,
            sector = "A",
            lat = -23.561684,
            lng = -46.655981,
            isOccupied = false
        )
        
        assertEquals(1, spot.id)
        assertEquals("A", spot.sector)
        assertEquals(-23.561684, spot.lat)
        assertEquals(-46.655981, spot.lng)
        assertEquals(false, spot.isOccupied)
    }

    @Test
    fun `test entry event dto creation`() {
        val entryEvent = EntryEventDto(
            licensePlate = "ABC1234",
            entryTime = LocalDateTime.now(),
            eventType = EventType.ENTRY
        )
        
        assertEquals("ABC1234", entryEvent.licensePlate)
        assertEquals(EventType.ENTRY, entryEvent.eventType)
        assertNotNull(entryEvent.entryTime)
    }

    @Test
    fun `test sector occupancy calculation`() {
        val occupancy = SectorOccupancyDto(
            sector = "A",
            occupiedSpots = 75,
            totalSpots = 100,
            occupancyPercentage = 75.0
        )
        
        assertEquals("A", occupancy.sector)
        assertEquals(75, occupancy.occupiedSpots)
        assertEquals(100, occupancy.totalSpots)
        assertEquals(75.0, occupancy.occupancyPercentage)
        assertFalse(occupancy.isFull())
    }

    @Test
    fun `test sector occupancy full`() {
        val occupancy = SectorOccupancyDto(
            sector = "A",
            occupiedSpots = 100,
            totalSpots = 100,
            occupancyPercentage = 100.0
        )
        
        assertTrue(occupancy.isFull())
    }

    @Test
    fun `test revenue response dto`() {
        val revenue = RevenueResponseDto(
            amount = BigDecimal("50.00"),
            currency = "BRL",
            timestamp = LocalDateTime.now()
        )
        
        assertEquals(BigDecimal("50.00"), revenue.amount)
        assertEquals("BRL", revenue.currency)
        assertNotNull(revenue.timestamp)
    }

    @Test
    fun `test system status dto`() {
        val status = SystemStatusDto()
        
        assertEquals("OK", status.status)
        assertEquals("Parking Management System", status.service)
        assertEquals("1.0.0", status.version)
        assertNotNull(status.timestamp)
    }
}
