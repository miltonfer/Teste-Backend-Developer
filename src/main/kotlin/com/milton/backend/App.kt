package com.milton.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Aplicação Spring Boot para gerenciamento de estacionamento
 */
@SpringBootApplication
class ParkingManagementApplication

/**
 * Inicia a aplicação Spring Boot
 */
fun main(args: Array<String>) {
    runApplication<ParkingManagementApplication>(*args)
}
