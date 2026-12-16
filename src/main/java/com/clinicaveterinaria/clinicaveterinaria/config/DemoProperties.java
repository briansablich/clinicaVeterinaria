package com.clinicaveterinaria.clinicaveterinaria.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Límites de la demo pública. Con valor 0 el límite queda desactivado (entorno de desarrollo).
 *
 * @param maxDuenios         máximo de dueños guardados
 * @param maxMascotas        máximo de mascotas guardadas
 * @param rateLimitPerMinute máximo de pedidos por minuto por IP
 */
@ConfigurationProperties(prefix = "app.demo")
public record DemoProperties(int maxDuenios, int maxMascotas, int rateLimitPerMinute) {
}
