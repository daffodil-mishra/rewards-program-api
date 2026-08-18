package com.retailer.rewards.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for OpenAPI 3 / Swagger documentation.
 * <p>
 * Provides metadata, description, and contact information for the Retailer Rewards API.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds and configures the OpenAPI specification bean.
     *
     * @return an {@link OpenAPI} instance with API metadata
     */
    @Bean
    public OpenAPI rewardsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Retailer Customer Rewards Program API")
                        .description("RESTful Web API for tracking purchase transactions and computing customer reward points per month and total.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Retailer API Support")
                                .email("api-support@retailer.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
