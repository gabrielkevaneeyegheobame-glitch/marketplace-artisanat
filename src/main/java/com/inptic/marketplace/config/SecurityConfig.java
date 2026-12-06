package com.inptic.marketplace.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Les mots de passe sont toujours chiffres avec BCrypt. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/produits", "/produits/**", "/login", "/inscription",
                        "/acces-refuse", "/error", "/webjars/**", "/css/**", "/uploads/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/vendeur/**").hasRole("VENDEUR")
                .requestMatchers("/panier/**", "/commandes/**", "/avis/**").hasRole("ACHETEUR")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("motDePasse")
                .successHandler((request, response, authentication) -> {
                    String cible = "/";
                    for (var autorite : authentication.getAuthorities()) {
                        if (autorite.getAuthority().equals("ROLE_ADMIN")) {
                            cible = "/admin";
                        } else if (autorite.getAuthority().equals("ROLE_VENDEUR")) {
                            cible = "/vendeur";
                        }
                    }
                    response.sendRedirect(request.getContextPath() + cible);
                })
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/?deconnexion").permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/acces-refuse"));
        return http.build();
    }
}
