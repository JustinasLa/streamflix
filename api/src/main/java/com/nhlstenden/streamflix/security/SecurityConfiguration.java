package com.nhlstenden.streamflix.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
public class SecurityConfiguration
{
    private static final int MINIMUM_SECRET_BYTE_LENGTH = 32;
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String ROLE_CLAIM_NAME = "role";
    private static final String ROLE_AUTHORITY_PREFIX = "ROLE_";
    private static final String CONTENT_MANAGER_ROLE = "CONTENT_MANAGER";
    private static final String[] CATALOGUE_PATHS = {
        "/v1/titles", "/v1/titles/**", "/v1/seasons/**", "/v1/episodes/**"
    };

    private static final String[] OPENAPI_PATHS = {
        "/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**"
    };

    private final SecretKey jwtSecretKey;

    public SecurityConfiguration(@Value("${streamflix.jwt.secret:}") String jwtSecret)
    {
        this.jwtSecretKey = this.createSecretKey(jwtSecret);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity httpSecurity,
        @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) throws Exception
    {
        AuthenticationEntryPoint authenticationEntryPoint = (request, response, authenticationException) ->
        {
            exceptionResolver.resolveException(request, response, null, authenticationException);
        };

        AccessDeniedHandler accessDeniedHandler = (request, response, accessDeniedException) ->
        {
            exceptionResolver.resolveException(request, response, null, accessDeniedException);
        };

        httpSecurity
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            .formLogin(formLogin -> formLogin.disable())
            .httpBasic(httpBasic -> httpBasic.disable())
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/actuator/health").permitAll()
                .requestMatchers("/v1/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, OPENAPI_PATHS).permitAll()
                .requestMatchers(HttpMethod.GET, "/v1/titles", "/v1/titles/**", "/v1/seasons/**", "/v1/episodes/**").permitAll()
                .requestMatchers(HttpMethod.POST, CATALOGUE_PATHS).hasRole(CONTENT_MANAGER_ROLE)
                .requestMatchers(HttpMethod.PUT, CATALOGUE_PATHS).hasRole(CONTENT_MANAGER_ROLE)
                .requestMatchers(HttpMethod.DELETE, CATALOGUE_PATHS).hasRole(CONTENT_MANAGER_ROLE)
                .anyRequest().authenticated())
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler))
            .oauth2ResourceServer(resourceServer -> resourceServer
                .jwt(jwt -> jwt.jwtAuthenticationConverter(this.createJwtAuthenticationConverter()))
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler));

        return httpSecurity.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtEncoder jwtEncoder()
    {
        return new NimbusJwtEncoder(new ImmutableSecret<>(this.jwtSecretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder()
    {
        return NimbusJwtDecoder.withSecretKey(this.jwtSecretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();
    }

    private SecretKey createSecretKey(String jwtSecret)
    {
        if (jwtSecret == null || jwtSecret.isBlank())
        {
            throw new IllegalStateException("Property streamflix.jwt.secret must be set.");
        }

        byte[] secretBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);

        if (secretBytes.length < MINIMUM_SECRET_BYTE_LENGTH)
        {
            throw new IllegalStateException(
                "Property streamflix.jwt.secret must be at least " + MINIMUM_SECRET_BYTE_LENGTH + " bytes long.");
        }

        return new SecretKeySpec(secretBytes, HMAC_ALGORITHM);
    }

    private JwtAuthenticationConverter createJwtAuthenticationConverter()
    {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName(ROLE_CLAIM_NAME);
        authoritiesConverter.setAuthorityPrefix(ROLE_AUTHORITY_PREFIX);

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return authenticationConverter;
    }
}
