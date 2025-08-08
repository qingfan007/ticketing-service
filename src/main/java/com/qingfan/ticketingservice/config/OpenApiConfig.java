package com.qingfan.ticketingservice.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ticketingOpenAPI() {
        return new OpenAPI()
                .openapi("3.0.1")
                .info(new Info()
                        .title("Ticketing & Event Microservice API")
                        .version("1.0.0")
                        .description("Event management, order/payment processing and ticket generation with Kafka-driven workflow.")
                )
                .externalDocs(new ExternalDocumentation()
                        .description("Project README")
                        .url("https://github.com/qingfan007/ticketing-service"));
    }

}
