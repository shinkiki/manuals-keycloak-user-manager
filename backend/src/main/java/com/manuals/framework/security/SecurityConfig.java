package com.manuals.framework.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ROLE_PREFIX = "ROLE_";

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/roles/**").hasAuthority("ROLE_SUPER_ADMIN")
                        .requestMatchers("/auth/**").hasAuthority("ROLE_SUPER_ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extractAuthorities);
        return converter;
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        Stream<String> realmRoles = extractRealmRoles(jwt);
        Stream<String> resourceRoles = extractResourceRoles(jwt);
    Stream<GrantedAuthority> authorities = Stream.concat(realmRoles, resourceRoles)
        .distinct()
        .map(SimpleGrantedAuthority::new)
        .map(GrantedAuthority.class::cast);
    return authorities.toList();
    }

    @SuppressWarnings("unchecked")
    private Stream<String> extractRealmRoles(Jwt jwt) {
        Object claim = jwt.getClaim("realm_access");
        if (claim instanceof Map<?, ?> map) {
            Object roles = map.get("roles");
            if (roles instanceof Collection<?> collection) {
                return collection.stream().map(Object::toString).map(this::normalizeRole);
            }
        }
        return Stream.empty();
    }

    @SuppressWarnings("unchecked")
    private Stream<String> extractResourceRoles(Jwt jwt) {
        Object claim = jwt.getClaim("resource_access");
        if (claim instanceof Map<?, ?> map) {
            return map.values().stream()
                    .filter(value -> value instanceof Map<?, ?>)
                    .flatMap(value -> {
                        Object roles = ((Map<?, ?>) value).get("roles");
                        if (roles instanceof Collection<?> collection) {
                            return collection.stream();
                        }
                        return Stream.<Object>empty();
                    })
                    .map(Object::toString)
                    .map(this::normalizeRole);
        }
        return Stream.empty();
    }

    private String normalizeRole(String role) {
        return role.startsWith(ROLE_PREFIX) ? role : ROLE_PREFIX + role.toUpperCase();
    }
}
