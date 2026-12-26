package com.maximiliano.sistema_agropecuario.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Configuration @EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return email -> usuarios.findByEmail(email.strip().toLowerCase(Locale.ROOT))
                .map(UsuarioPrincipal::new).orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
    }

    @Bean SecurityFilterChain security(HttpSecurity http, RespuestaSeguridad respuestas,
                                        UsuarioService service, UsuarioRepository usuarios) throws Exception {
        http.cors(cors -> {})
            // El cliente obtiene un token vinculado a la sesión en GET /api/auth/csrf.
            .csrf(csrf -> {})
            .requestCache(cache -> cache.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registro").permitAll()
                .requestMatchers("/api/usuarios/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll())
            .formLogin(form -> form.loginProcessingUrl("/api/auth/login").usernameParameter("email")
                .successHandler((req, res, auth) -> respuestas.usuario(res, service.actual(auth.getName())))
                .failureHandler((req, res, ex) -> respuestas.error(res, 401, "Correo o contraseña incorrectos, o cuenta pendiente de aprobación"))
                .permitAll())
            .logout(logout -> logout.logoutUrl("/api/auth/logout")
                .deleteCookies("JSESSIONID").invalidateHttpSession(true)
                .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, error) -> respuestas.error(res, 401, "Debe iniciar sesión"))
                .accessDeniedHandler((req, res, error) -> respuestas.error(res, 403, "No tiene permiso o el token CSRF es inválido")))
            .addFilterBefore(new LimiteAccesoFilter(respuestas), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new CuentaActivaFilter(usuarios, respuestas), AuthorizationFilter.class);
        return http.build();
    }

    @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String origins) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::strip).toList());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type", "X-CSRF-TOKEN", "X-XSRF-TOKEN"));
        cors.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }
}
