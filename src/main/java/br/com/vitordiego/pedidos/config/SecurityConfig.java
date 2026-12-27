package br.com.vitordiego.pedidos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SessionRegistry sessionRegistry) throws Exception {

        http
                .csrf(csrf -> csrf.spa())

                .sessionManagement(session -> session
                        .maximumSessions(-1)
                        .sessionRegistry(sessionRegistry)
                        .expiredUrl("/login?expired")
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/login", "/error")
                        .permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/sessao/csrf"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/sessao/usuario"
                        ).hasAnyRole("ADMIN", "OPERADOR")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/sessao/senha"
                        ).hasAnyRole("ADMIN", "OPERADOR")

                        .requestMatchers(
                                "/relatorios/**",
                                "/usuarios/**",
                                "/pagamentos/*/reembolsar",
                                "/estoques/reposicao"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).hasAnyRole("ADMIN", "OPERADOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/produtos/**",
                                "/categorias/**",
                                "/estoques/**"
                        ).hasAnyRole("ADMIN", "OPERADOR")

                        .requestMatchers(
                                "/produtos/**",
                                "/categorias/**",
                                "/estoques/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/clientes/**",
                                "/pedidos/**",
                                "/pagamentos/**"
                        ).hasAnyRole("ADMIN", "OPERADOR")

                        .anyRequest().denyAll()
                )

                .formLogin(form -> form
                        .defaultSuccessUrl("/swagger-ui.html", false)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
