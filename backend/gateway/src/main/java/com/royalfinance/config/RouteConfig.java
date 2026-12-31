package com.royalfinance.config;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.removeRequestHeader;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.setPath;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.GET;
import static org.springframework.web.servlet.function.RequestPredicates.path;

import com.royalfinance.security.AppUserDetails;
import com.royalfinance.security.InternalHeaders;
import com.royalfinance.security.InternalSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

/** Which service answers which address. Spring Security has already checked the login and CSRF token. */
@Configuration
public class RouteConfig {

	private final String secret;

	public RouteConfig(@Value("${app.internal.secret}") String secret) {
		this.secret = InternalSecret.check(secret);
	}

	@Bean
	RouterFunction<ServerResponse> applicationRoutes(@Value("${app.services.application}") String url) {
		return route("applications")
				.route(path("/api/v1/applications/**").or(path("/api/v1/customers/**")), http())
				.route(path("/api/v1/applications").or(path("/api/v1/customers")), http())
				.before(this::addIdentity)
				.before(removeRequestHeader("Cookie"))
				.before(uri(url))
				.build();
	}

	@Bean
	RouterFunction<ServerResponse> creditRatingRoutes(@Value("${app.services.credit-rating}") String url) {
		return route("credit-rating")
				.route(path("/api/v1/credit-score"), http())
				.before(this::addIdentity)
				.before(removeRequestHeader("Cookie"))
				.before(uri(url))
				.build();
	}

	@Bean
	RouterFunction<ServerResponse> cardRoutes(@Value("${app.services.card}") String url) {
		return route("card")
				.route(path("/api/v1/cards/**"), http())
				.before(this::addIdentity)
				.before(removeRequestHeader("Cookie"))
				.before(uri(url))
				.build();
	}

	@Bean
	RouterFunction<ServerResponse> applicationDocs(@Value("${app.services.application}") String url) {
		return docs("applications", url);
	}

	@Bean
	RouterFunction<ServerResponse> creditRatingDocs(@Value("${app.services.credit-rating}") String url) {
		return docs("credit-rating", url);
	}

	@Bean
	RouterFunction<ServerResponse> cardDocs(@Value("${app.services.card}") String url) {
		return docs("card", url);
	}

	private RouterFunction<ServerResponse> docs(String name, String url) {
		return route(name + "-docs")
				.route(GET("/docs/" + name), http())
				.before(this::addIdentity)
				.before(setPath("/v3/api-docs"))
				.before(uri(url))
				.build();
	}

	/**
	 * Tells the service who is logged in. Any value the browser sent in these headers is thrown away first,
	 * so a customer cannot pretend to be someone else.
	 */
	private ServerRequest addIdentity(ServerRequest request) {
		return ServerRequest.from(request).headers(headers -> {
			headers.remove(InternalHeaders.USER_ID);
			headers.set(InternalHeaders.SECRET, secret);
			Authentication login = SecurityContextHolder.getContext().getAuthentication();
			if (login != null && login.getPrincipal() instanceof AppUserDetails user) {
				headers.set(InternalHeaders.USER_ID, user.getId().toString());
			}
		}).build();
	}
}
