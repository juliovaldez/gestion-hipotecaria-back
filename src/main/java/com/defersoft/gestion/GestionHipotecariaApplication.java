package com.defersoft.gestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Aplicación principal del Sistema de Gestión Hipotecaria.
 * 
 * Este sistema permite a brokers gestionar clientes, documentos,
 * generar formatos bancarios y crear paquetes completos de expedientes.
 * 
 * Arquitectura: Hexagonal (Puertos y Adaptadores)
 * 
 * @author Defersoft Development Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class GestionHipotecariaApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionHipotecariaApplication.class, args);
    }
}
