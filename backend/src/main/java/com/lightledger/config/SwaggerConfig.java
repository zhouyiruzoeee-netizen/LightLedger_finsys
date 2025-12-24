package com.lightledger.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("财务管理系统 API 文档")
                        .version("1.0.0")
                        .description("财务管理系统后端API接口文档")
                        .contact(new Contact()
                                .name("LightLedger")
                                .email("support@lightledger.com")));
    }
}





