package com.platform.tmf620.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tmf620OpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TMF620 Product Catalog Management API")
                        .description("Digital Voucher Reseller Platform — Product Catalog")
                        .version("v5.0")
                        .contact(new Contact()
                                .name("Bala Farhad")
                                .url("https://vouchers.balakhudhur.com"))
                        .license(new License()
                                .name("TMF Open API")
                                .url("https://www.tmforum.org/oda/open-apis/table/")))
                .externalDocs(new ExternalDocumentation()
                        .description("TMF620 Spec")
                        .url("https://www.tmforum.org/resources/tmf620/"))
                .addServersItem(new Server()
                        .url("https://vouchers.balakhudhur.com")
                        .description("Production"))
                .addServersItem(new Server()
                        .url("http://localhost:8080")
                        .description("Local Development"));
    }
}