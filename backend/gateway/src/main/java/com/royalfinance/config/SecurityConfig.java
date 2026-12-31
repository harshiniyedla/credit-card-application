package com.royalfinance.config;

import com.royalfinance.enums.AuditAction;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.security.AppUserDetails;
import com.royalfinance.security.CustomUserDetailsService;
import com.royalfinance.security.SecurityErrorWriter;
import jakarta.servlet.DispatcherType;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/** Who may call what, and how sessions, CSRF, CORS and logout work. */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private static final String API = "/api/v1";

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityErrorWriter errorWriter,
			CsrfTokenRepository csrfTokens, SecurityContextRepository contextRepository,
			LogoutHandler auditLogout) throws Exception {
		return http
				.authorizeHttpRequests(rules -> rules
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						.requestMatchers(HttpMethod.GET, API + "/auth/csrf").permitAll()
						.requestMatchers(HttpMethod.POST, API + "/auth/register", API + "/auth/login").permitAll()
						.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
						.requestMatchers(HttpMethod.GET, "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/docs/*").permitAll()
						// Everything else needs login, so an address we forget to list is closed, not open.
						.anyRequest().authenticated())
				.csrf(csrf -> csrf.csrfTokenRepository(csrfTokens))
				.cors(cors -> { })
				.securityContext(context -> context.securityContextRepository(contextRepository))
				// Do not create a session just to remember which page was refused.
				.requestCache(cache -> cache.disable())
				.formLogin(form -> form.disable())
				.httpBasic(basic -> basic.disable())
				.logout(logout -> logout
						.logoutUrl(API + "/auth/logout")
						.addLogoutHandler(auditLogout)
						.invalidateHttpSession(true)
						.deleteCookies("RF_SESSION")
						.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
				.exceptionHandling(errors -> errors
						.authenticationEntryPoint(errorWriter)
						.accessDeniedHandler(errorWriter))
				.build();
	}

	/** BCrypt with strength 12: slow on purpose, so stolen hashes are hard to guess. */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);
	}

	@Bean
	AuthenticationManager authenticationManager(CustomUserDetailsService userDetails, PasswordEncoder encoder) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetails);
		provider.setPasswordEncoder(encoder);
		return new ProviderManager(provider);
	}

	/** The logged-in person is kept in the server-side session. */
	@Bean
	SecurityContextRepository securityContextRepository() {
		return new HttpSessionSecurityContextRepository();
	}

	@Bean
	CsrfTokenRepository csrfTokenRepository() {
		return new HttpSessionCsrfTokenRepository();
	}

	/** At login: change the session ID (stops session fixation) and replace the CSRF token. */
	@Bean
	SessionAuthenticationStrategy sessionAuthenticationStrategy(CsrfTokenRepository csrfTokens) {
		return new CompositeSessionAuthenticationStrategy(List.of(
				new ChangeSessionIdAuthenticationStrategy(),
				new CsrfAuthenticationStrategy(csrfTokens)));
	}

	@Bean
	LogoutHandler auditLogout(ApplicationEventPublisher events) {
		return (request, response, authentication) -> {
			if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails user) {
				events.publishEvent(AuditEvent.userSuccess(user.getId(), AuditAction.LOGGED_OUT));
			}
		};
	}

	/** CORS: only our own frontend may call the API from a browser. */
	@Bean
	CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") List<String> origins) {
		CorsConfiguration cors = new CorsConfiguration();
		cors.setAllowedOrigins(origins);
		cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
		cors.setAllowedHeaders(List.of("Content-Type", "X-CSRF-TOKEN"));
		cors.setAllowCredentials(true);
		cors.setMaxAge(Duration.ofMinutes(30));

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/**", cors);
		return source;
	}
}
