package com.netvision.sys.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI Configuration class.
 * Automatically scans controller endpoints and exposes beautiful documentation UI.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI netVisionOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("NetVision - Smart Network Device Management System REST API")
                        .description("Production-quality Enterprise APIs for registering network devices, updating firmware, checking health states, searching devices, and monitoring dashboard statistics.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("NetVision Backend Engineering")
                                .email("support@netvision.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
