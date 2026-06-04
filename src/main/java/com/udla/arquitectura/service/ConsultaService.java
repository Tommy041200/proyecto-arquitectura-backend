package com.udla.arquitectura.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class ConsultaService {

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> ejecutarFlujoCompleto(String email, String ruc, String placa) {
        Map<String, Object> respuestaFinal = new HashMap<>();
        respuestaFinal.put("email", email);

        // 1. Verificar si existe en el SRI
        String urlExisteSri = "https://srienlinea.sri.gob.ec/sri-catastro-sujeto-servicio-internet/rest/ConsolidadoContribuyente/existePorNumeroRuc?numeroRuc=" + ruc;
        Boolean existeSri = restTemplate.getForObject(urlExisteSri, Boolean.class);

        if (Boolean.TRUE.equals(existeSri)) {
            // 2. Obtener datos del Contribuyente
            String urlDatosSri = "https://srienlinea.sri.gob.ec/sri-catastro-sujeto-servicio-internet/rest/ConsolidatedContribuyente/obtenerPorNumerosRuc?&ruc=" + ruc;
            Object datosContribuyente = restTemplate.getForObject(urlDatosSri, Object.class);
            respuestaFinal.put("contribuyente", datosContribuyente);

            // 3. Obtener datos del Vehículo
            String urlVehiculo = "https://srienlinea.sri.gob.ec/sri-matriculacion-vehicular-recaudacion-servicio-internet/rest/BaseVehiculo/obtenerPorNumeroPlacaOPorNumeroCampvOPorNumeroCpn?numeroPlacaCampvCpn=" + placa;
            Object datosVehiculo = restTemplate.getForObject(urlVehiculo, Object.class);
            respuestaFinal.put("vehiculo", datosVehiculo);
        } else {
            respuestaFinal.put("error", "No es un contribuyente activo del SRI.");
            return respuestaFinal;
        }

        // 4. Obtener puntos de la ANT (Con patrón Cache-Aside aplicado)
        String cedula = ruc.substring(0, 10); // Extrae la cédula del RUC
        try {
            Object puntosAnt = obtenerPuntosAntConCache(cedula, placa);
            respuestaFinal.put("licencia_ant", puntosAnt);
        } catch (Exception e) {
            // Si la API de la ANT falla y no hay caché, se maneja la baja disponibilidad graciosamente
            respuestaFinal.put("licencia_ant", "Información de la ANT no disponible temporalmente (sin respaldo en caché).");
        }

        return respuestaFinal;
    }

    // Patrón Cache-Aside: Guarda en la caché 'puntos_ant_cache' si la llamada es exitosa
    @Cacheable(value = "puntos_ant_cache", key = "#cedula")
    public Object obtenerPuntosAntConCache(String cedula, String placa) {
        String urlAnt = "https://consultaweb.ant.gob.ec/PortalWEB/paginas/clientes/clp_grid_citaciones.jsp?ps_tipo_identificacion=CED&ps_identificacion=" + cedula + "&ps_placa=" + placa;
        return restTemplate.getForObject(urlAnt, String.class);
    }
}