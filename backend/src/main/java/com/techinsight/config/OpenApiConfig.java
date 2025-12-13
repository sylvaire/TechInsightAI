package com.techinsight.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3.0 文档配置
 *
 * @author TechInsight Team
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI techInsightOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TechInsight AI Platform API")
                        .description("基于 AI Agent 的技术信息整合平台 API 文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("TechInsight Team")
                                .email("support@techinsight.com")
                                .url("https://github.com/techinsight/ai-platform"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/api").description("开发环境"),
                        new Server().url("https://api.techinsight.com").description("生产环境")
                ));
    }
}
