package com.example.cursosapi;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
        info = @Info(
                title = "API de Cursos",
                version = "1.0",
                description = "Sistema de gerenciamento de cursos, alunos e matrículas"
        )
)
@SpringBootApplication
public class CursosApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CursosApiApplication.class, args);
    }
}
