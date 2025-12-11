package com.exiaTechnologies.indicateur.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Convertisseur JWT personnalisé pour extraire les rôles depuis Keycloak
 * ✅ Sécurisé avec validation et logging
 *
 * @version 2.0 - Audit Ready
 * @author Exia Technologies
 */
@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthConverter.class);
    private static final String REALM_ACCESS_CLAIM = "realm_access";
    private static final String ROLES_CLAIM = "roles";
    private static final String USERNAME_CLAIM = "preferred_username";

    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter;

    public JwtAuthConverter() {
        this.jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
    }

    /**
     * Convertit un JWT en AbstractAuthenticationToken avec rôles extraits
     *
     * @param jwt Token JWT à convertir
     * @return Token d'authentification avec autorités
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            // Extraction du username (avec validation)
            String username = extractUsername(jwt);

            // Combinaison des autorités standard + rôles Keycloak
            Collection<GrantedAuthority> authorities = Stream.concat(
                    jwtGrantedAuthoritiesConverter.convert(jwt).stream(),
                    extractRealmRoles(jwt).stream()
            ).collect(Collectors.toSet());

            // Log sécurisé (sans données sensibles)
            log.debug("Authentication successful for user: {} with {} authorities",
                    username, authorities.size());

            return new JwtAuthenticationToken(jwt, authorities, username);

        } catch (Exception e) {
            log.error("Error converting JWT to Authentication Token: {}", e.getMessage());
            throw new IllegalStateException("JWT conversion failed", e);
        }
    }

    /**
     * Extrait les rôles depuis realm_access dans le JWT
     * ✅ Validation stricte avec gestion des cas limites
     *
     * @param jwt Token JWT
     * @return Collection d'autorités (rôles)
     */
    private Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {
        // Vérification de la présence du claim realm_access
        Map<String, Object> realmAccess = jwt.getClaim(REALM_ACCESS_CLAIM);

        if (realmAccess == null || realmAccess.isEmpty()) {
            log.warn("No realm_access claim found in JWT for user: {}",
                    Optional.ofNullable(jwt.getClaim(USERNAME_CLAIM)));
            return Collections.emptySet();
        }

        // Extraction des rôles
        Object rolesObj = realmAccess.get(ROLES_CLAIM);

        if (!(rolesObj instanceof Collection)) {
            log.warn("Invalid roles format in realm_access for user: {}",
                    Optional.ofNullable(jwt.getClaim(USERNAME_CLAIM)));
            return Collections.emptySet();
        }

        @SuppressWarnings("unchecked")
        Collection<String> roles = (Collection<String>) rolesObj;

        // Filtrage et validation des rôles
        Set<GrantedAuthority> authorities = roles.stream()
                .filter(this::isValidRole)
                .map(role -> new SimpleGrantedAuthority(sanitizeRole(role)))
                .collect(Collectors.toSet());

        log.debug("Extracted {} realm roles from JWT", authorities.size());

        return authorities;
    }

    /**
     * Extrait le username depuis le JWT avec validation
     *
     * @param jwt Token JWT
     * @return Username extrait
     */
    private String extractUsername(Jwt jwt) {
        String username = jwt.getClaim(USERNAME_CLAIM);

        if (username == null || username.isBlank()) {
            log.error("Username claim '{}' is missing or empty in JWT", USERNAME_CLAIM);
            throw new IllegalArgumentException("Invalid JWT: missing username");
        }

        return username.trim();
    }

    /**
     * Valide qu'un rôle est conforme aux règles de sécurité
     * ✅ Prévention d'injection de rôles malveillants
     *
     * @param role Rôle à valider
     * @return true si le rôle est valide
     */
    private boolean isValidRole(String role) {
        if (role == null || role.isBlank()) {
            return false;
        }

        // Regex stricte : alphanumerique, underscore, tiret (pas d'espaces ou caractères spéciaux)
        boolean isValid = role.matches("^[A-Za-z0-9_-]+$");

        if (!isValid) {
            log.warn("Invalid role format detected and rejected: {}", role);
        }

        return isValid;
    }

    /**
     * Nettoie un rôle pour éviter les injections
     *
     * @param role Rôle à nettoyer
     * @return Rôle nettoyé
     */
    private String sanitizeRole(String role) {
        return role.trim().toUpperCase();
    }
}