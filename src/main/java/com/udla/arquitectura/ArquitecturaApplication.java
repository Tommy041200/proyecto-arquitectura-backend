package com.udla.arquitectura;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.Collections;

@SpringBootApplication
public class ArquitecturaApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ArquitecturaApplication.class);
        // Forzamos el puerto 8083 directamente desde el código duro
        app.setDefaultProperties(Collections.singletonMap("server.port", "8088"));
        app.run(args);
    }
}