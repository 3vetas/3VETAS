package com.api.tresvetas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada que inicia la aplicación Spring Boot de 3VETAS.
 */
@SpringBootApplication
public class Application {

	/**
	 * Ejecuta la operación main definida por este componente.
     * @param args parámetro de la operación
	 */
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
