package com.royalfinance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Title and description of the API documentation page. */
@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI royalFinanceApi() {
		return new OpenAPI().info(new Info()
				.title("Royal Finance login API")
				.version("v1")
				.description("Login uses a session cookie, and every "
						+ "POST, PUT and PATCH needs the X-CSRF-TOKEN header from GET /api/v1/auth/csrf."));
	}
}
