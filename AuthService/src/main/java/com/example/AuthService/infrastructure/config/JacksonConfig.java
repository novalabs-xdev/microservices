package com.example.AuthService.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 1. Support des types Java 8 Date/Time
        mapper.registerModule(new JavaTimeModule());

        // 2. Écrit les dates au format ISO-8601 (String) au lieu de timestamps
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 3. Ignore les champs null dans le JSON de sortie (Optionnel, plus propre)
        // mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return mapper;
    }
}