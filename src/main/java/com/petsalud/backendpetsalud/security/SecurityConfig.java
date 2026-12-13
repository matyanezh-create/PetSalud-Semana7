package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.*;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UsuarioDetailsService usuarioDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var cookies = CookieCsrfTokenRepository.withHttpOnlyFalse();
        http
                .csrf(csrf -> csrf
                        .csrfTokenRequestHandler(new org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler())
                        .csrfTokenRepository(cookies)
                )
                // Basic puede borrar la cookie al autenticar. Renovarla antes de responder.
                .addFilterAfter((request, response, chain) -> {
                    var req = (jakarta.servlet.http.HttpServletRequest) request;
                    var res = (jakarta.servlet.http.HttpServletResponse) response;
                    if (req.getRequestURI().startsWith("/swagger-ui") ||
                            req.getHeader("Authorization") != null) {
                        if (req.getHeader("Authorization") != null) {
                            cookies.saveToken(cookies.generateToken(req), req, res);
                        } else {
                            cookies.loadDeferredToken(req, res).get();
                        }
                    }
                    chain.doFilter(request, response);
                }, org.springframework.security.web.session.SessionManagementFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/csrf").permitAll()
                        .requestMatchers("/api/usuarios/registro", "/api/login").permitAll()
                        .requestMatchers("/api/admin/**").hasAuthority("ADMIN")
                        .requestMatchers("/api/veterinario/**").hasAnyAuthority("VETERINARIO", "ADMIN")
                        .anyRequest().authenticated()
                )
                .userDetailsService(usuarioDetailsService)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .httpBasic(withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Necesario para la autenticación en AuthController
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}



