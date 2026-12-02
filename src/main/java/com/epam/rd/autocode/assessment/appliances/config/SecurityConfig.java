package com.epam.rd.autocode.assessment.appliances.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails employee = User.builder()
                .username("employee@gmail.com")
                .password(encoder.encode("111"))
                .roles("EMPLOYEE")
                .build();

        UserDetails client = User.builder()
                .username("client@gmail.com")
                .password(encoder.encode("111"))
                .roles("CLIENT")
                .build();

        return new InMemoryUserDetailsManager(employee, client);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/styles/**", "/css/**", "/js/**", "/h2-console/**").permitAll()
                        .requestMatchers("/clients/**", "/employees/**", "/manufacturers/**", "/appliances/add", "/appliances/add-appliance", "/appliances/*/edit", "/appliances/*/delete", "/orders/*/approved", "/orders/*/unapproved").hasRole("EMPLOYEE")
                        .requestMatchers("/appliances", "/orders/**").hasAnyRole("EMPLOYEE", "CLIENT")
                        .anyRequest().authenticated()
                )
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults())
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));

        return http.build();
    }
}