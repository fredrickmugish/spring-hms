package com.clinic.config;

import com.clinic.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests((requests) -> requests
                .requestMatchers("/", "/h2/**", "/webjars/**", "/css/**", "/js/**").permitAll()
                .requestMatchers("/patients/**").hasAnyRole("RECEPTION", "CASHIER", "ADMIN")
                .requestMatchers("/cashier/**").hasAnyRole("CASHIER", "ADMIN")
                .requestMatchers("/doctor/**", "/visits/**").hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers("/lab/**").hasAnyRole("LAB_TECH", "ADMIN")
                .requestMatchers("/pharmacy/**").hasAnyRole("PHARMACIST", "ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin((form) -> form
                .successHandler(customAuthenticationSuccessHandler())
                .permitAll()
            )
            .logout((logout) -> logout.permitAll())
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**", "/console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return new CustomSuccessHandler();
    }
}
