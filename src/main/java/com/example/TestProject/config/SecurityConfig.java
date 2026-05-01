package com.example.TestProject.config;

import com.example.TestProject.security.JwtAuthenticationFilter;
import com.example.TestProject.security.RestAccessDeniedHandler;
import com.example.TestProject.security.RestAuthenticationEntryPoint;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.spec.SecretKeySpec;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter,
                                                   RestAuthenticationEntryPoint authenticationEntryPoint,
                                                   RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
        // ---------- FRONTEND ----------
        .requestMatchers(
                "/",
                "/index.html",
                "/auth",
                "/courses",
                "/courses/*",
                "/profile",
                "/favicon.ico",
                "/logo-ssau.png",
                "/assets/**",
                "/media/**",
                "/error",
                "/**/*.js",
                "/**/*.css",
                "/**/*.map",
                "/**/*.png",
                "/**/*.jpg",
                "/**/*.jpeg",
                "/**/*.svg",
                "/**/*.webp",
                "/**/*.ico"
        ).permitAll()

        // ---------- PUBLIC API ----------
        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll()

        // ---------- ADMIN ----------
        .requestMatchers(HttpMethod.GET, "/api/courses/manage/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.POST, "/api/categories/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/categories/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.POST, "/api/courses").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/courses/*").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/courses/*").hasRole("ADMIN")

        // ---------- PUBLIC API ----------
        .requestMatchers(HttpMethod.GET, "/api/categories/**").permitAll()
        .requestMatchers(HttpMethod.GET, "/api/courses/**").permitAll()

        // ---------- AUTHENTICATED API ----------
        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
        .requestMatchers(HttpMethod.POST, "/api/courses/*/enrollments").authenticated()
        .requestMatchers(HttpMethod.GET, "/api/enrollments/me").authenticated()
        .requestMatchers(HttpMethod.PATCH, "/api/enrollments/*").authenticated()
        .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
        .requestMatchers(HttpMethod.GET, "/api/users/instructors").hasRole("ADMIN")

        // ---------- INSTRUCTOR / ADMIN ----------
        .requestMatchers("/api/courses/*/lessons/**").hasAnyRole("ADMIN", "INSTRUCTOR")
        .requestMatchers("/api/lessons/*/assignments/**").hasAnyRole("ADMIN", "INSTRUCTOR")

        // ---------- EVERYTHING ELSE INSIDE API ----------
        .requestMatchers("/api/**").authenticated()

        // ---------- ALL OTHER NON-API ROUTES ----------
        .anyRequest().permitAll())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecretKey secretKey(JwtProperties jwtProperties) {
        return new SecretKeySpec(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {
        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:4200", "http://127.0.0.1:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
