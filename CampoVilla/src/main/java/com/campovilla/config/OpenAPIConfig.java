package com.campovilla.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI campoVillaOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl("http://localhost:8080");
        devServer.setDescription("Servidor de desarrollo");

        Server prodServer = new Server();
        prodServer.setUrl("https://campovilla.com");
        prodServer.setDescription("Servidor de producción");

        Contact contact = new Contact();
        contact.setEmail("contacto@campovilla.com");
        contact.setName("Campo Villa");
        contact.setUrl("https://www.campovilla.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Campo Villa - API de Gestión de Reservas")
                .version("1.0.0")
                .contact(contact)
                .description("API REST para la gestión de reservas de canchas deportivas. "
                        + "Permite administrar usuarios, canchas, reservas, pagos y reportes.")
                .termsOfService("https://www.campovilla.com/terminos")
                .license(mitLicense);

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer));
    }
}
