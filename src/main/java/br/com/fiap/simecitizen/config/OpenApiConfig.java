package br.com.fiap.simecitizen.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI simeCitizenOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SIME-Citizen API")
                        .version("v1")
                        .description("""
                                API REST do SIME-Citizen (Global Solution 2026.2 - CitizenTech).
                                Monitora regiões de risco, recebe eventos urbanos reportados por cidadãos \
                                (alagamentos, deslizamentos, quedas de árvore...) e emite alertas à população.""")
                        .contact(new Contact().name("Equipe SIME-Citizen - FIAP 3SIR")))
                .tags(List.of(
                        new Tag().name("Regiões").description("Regiões/bairros monitorados"),
                        new Tag().name("Cidadãos").description("Cidadãos cadastrados"),
                        new Tag().name("Eventos Urbanos").description("Ocorrências urbanas registradas"),
                        new Tag().name("Alertas Urbanos").description("Alertas emitidos à população")));
    }
}
