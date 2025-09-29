package com.milton.backend.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import com.milton.backend.service.GarageService
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ApplicationConfig {
    
    @Bean
    fun objectMapper(): ObjectMapper {
        return ObjectMapper().apply {
            registerKotlinModule()
            registerModule(JavaTimeModule())
            findAndRegisterModules()
        }
    }
    
    /**
     * Inicializa dados da garagem na inicialização da aplicação
     */
    @Bean
    fun initializeGarageData(garageService: GarageService) = ApplicationRunner {
        garageService.loadGarageData()
    }
}
