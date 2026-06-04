package com.udla.arquitectura.controller;

import com.udla.arquitectura.service.ConsultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consulta")
@CrossOrigin(origins = "http://localhost:4200")  // Evita problemas de CORS con React
public class ConsultaController {

    @Autowired
    private ConsultaService consultaService;

    @GetMapping("/procesar")
    public ResponseEntity<?> procesarConsulta(
            @RequestParam String email, 
            @RequestParam String ruc, 
            @RequestParam String placa) {
        try {
            var resultado = consultaService.ejecutarFlujoCompleto(email, ruc, placa);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error en el procesamiento: " + e.getMessage());
        }
    }
}