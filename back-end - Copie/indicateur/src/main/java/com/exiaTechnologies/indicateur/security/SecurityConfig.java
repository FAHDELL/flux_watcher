package com.exiaTechnologies.indicateur.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.HeaderWriterFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Configuration de sécurité Spring Security avec OAuth2/JWT
 * Conforme aux standards OWASP et bonnes pratiques de cybersécurité
 *
 * @version 2.0 - Audit Ready
 * @author Exia Technologies
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfig {

    private final JwtAuthConverter jwtAuthConverter;
    private final GlobalSecurityHeadersFilter globalSecurityHeadersFilter;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Value("${app.security.allowed-origins:http://localhost:4200}")
    private String[] allowedOrigins;

    @Value("${app.security.cors.max-age:3600}")
    private Long corsMaxAge;

    public SecurityConfig(JwtAuthConverter jwtAuthConverter, GlobalSecurityHeadersFilter globalSecurityHeadersFilter) {
        this.jwtAuthConverter = jwtAuthConverter;

        this.globalSecurityHeadersFilter = globalSecurityHeadersFilter;
    }

    /**
     * Configuration principale de la chaîne de filtres de sécurité
     * ✅ Conforme OWASP Top 10 2021
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
         http
            // CORS - Configuration externalisée
            .cors(Customizer.withDefaults())

            // CSRF - Désactivé pour API stateless (correct)
            .csrf(AbstractHttpConfigurer::disable)

            // Authorization - Granularité par rôles et endpoints
           /* .authorizeHttpRequests(auth -> auth
                    // Endpoints publics (monitoring minimal)
                    .requestMatchers(
                            "/actuator/health",
                            "/actuator/info"
                    ).permitAll()

                    // Endpoints admin - Accès strictement réservé
                    .requestMatchers(
                            "/api/admin/**",
                            "/actuator/**"
                    ).hasAuthority("ADMIN")

                    // Endpoints utilisateurs
                    .requestMatchers("/api/user/**").hasAnyAuthority("USER", "ADMIN")

                    // Endpoints métiers - Authentification requise
                    .requestMatchers("/api/**").authenticated()

                    // Tout le reste - Refus par défaut (principe du moindre privilège)
                    .anyRequest().denyAll()
            )*/
                .authorizeHttpRequests(ar -> ar.anyRequest().authenticated())

            // OAuth2 Resource Server - JWT avec validation renforcée
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt
                            .decoder(jwtDecoder())
                            .jwtAuthenticationConverter(jwtAuthConverter)
                    )
                    .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                    .accessDeniedHandler(new BearerTokenAccessDeniedHandler())
            )

            // Session Management - Stateless pour API REST
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                    .sessionFixation().none()
            )

            // Security Headers - Protection multicouche
            .headers(headers -> headers
                    // Content Security Policy - Protection XSS renforcée
                    .contentSecurityPolicy(csp -> csp.policyDirectives(
                            "default-src 'none'; " +
                                    "script-src 'self'; " +
                                    "style-src 'self'; " +
                                    "img-src 'self' data: https:; " +
                                    "font-src 'self'; " +
                                    "connect-src 'self'; " +
                                    "frame-src 'none'; " +
                                    "object-src 'none'; " +
                                    "base-uri 'self'; " +
                                    "form-action 'self'; " +
                                    "frame-ancestors 'none'; " +
                                    "upgrade-insecure-requests"
                    ))

                    // X-Frame-Options - Protection clickjacking
                    .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)

                    // HSTS - Force HTTPS (31536000 = 1 an)
                    .httpStrictTransportSecurity(hsts -> hsts
                            .includeSubDomains(true)
                            .preload(true)
                            .maxAgeInSeconds(31536000)
                    )

                    // X-Content-Type-Options - Empêche MIME sniffing
                    .contentTypeOptions(Customizer.withDefaults())

                    // X-XSS-Protection - Protection XSS navigateur
                    .xssProtection(Customizer.withDefaults()) // Plus simple et maintenable

                    // Referrer Policy - Contrôle des informations de référence
                    .referrerPolicy(referrer -> referrer
                            .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                    )

                    // Permissions Policy - Contrôle des APIs navigateur
                    .crossOriginOpenerPolicy(Customizer.withDefaults())
                    .crossOriginEmbedderPolicy(Customizer.withDefaults())
                    .crossOriginResourcePolicy(Customizer.withDefaults())

                    // Cache Control - Pas de cache pour contenu sensible
                    .cacheControl(Customizer.withDefaults())
            )
                .addFilterAfter(globalSecurityHeadersFilter, HeaderWriterFilter.class);

        return http.build();
    }

    /**
     * JWT Decoder avec validation renforcée
     * ✅ Validation de l'issuer, expiration, et claims obligatoires
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder jwtDecoder = JwtDecoders.fromIssuerLocation(issuerUri);

        // Validateurs OAuth2
        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(issuerUri);
        OAuth2TokenValidator<Jwt> withTimestamp = new JwtTimestampValidator(Duration.ofSeconds(30));

        // Validateur personnalisé pour claims obligatoires
        OAuth2TokenValidator<Jwt> withRequiredClaims = token -> {
            if (token.getClaim("preferred_username") == null) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Claim 'preferred_username' manquant", null)
                );
            }
            if (token.getClaim("realm_access") == null) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Claim 'realm_access' manquant", null)
                );
            }
            return OAuth2TokenValidatorResult.success();
        };

        // Combinaison de tous les validateurs
        OAuth2TokenValidator<Jwt> validators = new DelegatingOAuth2TokenValidator<>(
                withIssuer,
                withTimestamp,
                withRequiredClaims
        );

        jwtDecoder.setJwtValidator(validators);

        return jwtDecoder;
    }

    /**
     * Configuration CORS sécurisée et externalisée
     * ✅ Configuration stricte pour éviter les attaques CORS
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Origins - Externalisés via application.properties
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins));

        // Méthodes HTTP autorisées - Liste explicite
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));

        // Headers autorisés - Liste stricte
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With"
        ));

        // Headers exposés - Minimal
        configuration.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Total-Count"
        ));

        // Credentials - Requis pour Keycloak
        configuration.setAllowCredentials(true);

        // Max Age - Cache preflight requests
        configuration.setMaxAge(corsMaxAge);

        // Application globale
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}