package com.defersoft.gestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicación principal del Sistema de Gestión Hipotecaria.
 * 
 * Este sistema permite a brokers gestionar clientes, documentos,
 * generar formatos bancarios y crear paquetes completos de expedientes.
 * 
 * Arquitectura: Hexagonal (Puertos y Adaptadores)
 * 
 * La auditoría JPA está configurada en AuditConfig.
 * 
 * @author Defersoft Development Team
 * @version 1.0.0
 */
@SpringBootApplication
public class GestionHipotecariaApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionHipotecariaApplication.class, args);
    }
}
