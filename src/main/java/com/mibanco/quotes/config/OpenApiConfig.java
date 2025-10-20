package com.mibanco.quotes.config;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;

@Configuration public class OpenApiConfig{
    @Bean
    public OpenAPI open(){

    return new OpenAPI()
            .info(new Info().
                    title("Mi Banco - Quotes API").version("v1"))
                    .components(new Components()
                            .addSecuritySchemes("apiKey", new SecurityScheme()
                                    .type(SecurityScheme.Type.APIKEY)
                                    .in(SecurityScheme.In.HEADER)
                                    .name("X-API-KEY")))
            .addSecurityItem(new SecurityRequirement()
                    .addList("apiKey"));
    }

}