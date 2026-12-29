package com.mbemlevel.camrail;

import java.util.List;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    OpenAPI documentation() {
        return new OpenAPI()
            .info(new Info().title("API Camrail Douala").version("1.0"))
            .servers(List.of(new Server().url("/")));   // meme adresse que le site
    }
}
