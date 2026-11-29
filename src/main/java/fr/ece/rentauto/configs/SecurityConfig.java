package fr.ece.rentauto.configs;

import jakarta.servlet.RequestDispatcher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/error",
                                "/assets/**",
                                "/uploads/**",
                                "/login",
                                "/register",
                                "/update-password",
                                "/api/auth/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/actuator/health",
                                "/actuator/prometheus"
                        ).permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/users/update-password").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/new-user").permitAll()

                        // Dashboard
                        .requestMatchers("/redirect", "/").authenticated()

                        .requestMatchers(HttpMethod.GET, "/home").hasAnyRole("CUSTOMER")
                        .requestMatchers(HttpMethod.GET, "/admin/dashboard").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/staff/dashboard").hasAnyRole("AGENT")
                        .requestMatchers(HttpMethod.GET, "/manager/dashboard").hasAnyRole("MANAGER")

                        // Agency
                        .requestMatchers(HttpMethod.GET, "/agency", "/api/agencies/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/agencies/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/agencies/**").hasAnyRole("ADMIN")

                        // Bookings
                        .requestMatchers(HttpMethod.GET, "/customer/booking").hasAnyRole("CUSTOMER")
                        .requestMatchers(HttpMethod.GET, "/booking").hasAnyRole("MANAGER", "AGENT")
                        .requestMatchers(HttpMethod.POST, "/api/bookings/**").hasAnyRole("CUSTOMER", "AGENT", "MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/bookings/**").hasAnyRole("CUSTOMER")

                        // Customers
                        .requestMatchers(HttpMethod.GET, "/customer", "/api/customers/**").hasAnyRole("AGENT", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/customers/**").hasAnyRole("AGENT", "MANAGER", "CUSTOMER")
                        .requestMatchers(HttpMethod.PUT, "/api/customers/**").hasAnyRole("AGENT", "MANAGER")

                        // Contract
                        .requestMatchers(HttpMethod.GET, "/api/contract/**").hasAnyRole("AGENT", "MANAGER", "CUSTOMER")
                        .requestMatchers(HttpMethod.POST, "/api/contract/**").hasAnyRole("AGENT", "MANAGER", "CUSTOMER")
                        .requestMatchers(HttpMethod.PUT, "/api/contract/**").hasAnyRole("AGENT", "MANAGER", "CUSTOMER")

                        // Equipments
                        .requestMatchers(HttpMethod.GET, "/equipment", "/api/equipments/**").hasAnyRole("AGENT", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/equipments/**").hasAnyRole("MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/equipments/**").hasAnyRole("MANAGER")

                        // Maintenance
                        .requestMatchers(HttpMethod.GET, "/api/maintenances/**").hasAnyRole("AGENT", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/maintenances/**").hasAnyRole("MANAGER", "AGENT")
                        .requestMatchers(HttpMethod.PUT, "/api/maintenances/**").hasAnyRole("MANAGER", "AGENT")

                        // Payments
                        .requestMatchers(HttpMethod.GET, "/payment").hasAnyRole("AGENT", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/payments/**").hasAnyRole("AGENT", "MANAGER", "CUSTOMER")
                        .requestMatchers(HttpMethod.POST, "/api/payments/**").hasAnyRole("AGENT", "MANAGER", "CUSTOMER")
                        .requestMatchers(HttpMethod.PUT, "/api/payments/**").hasAnyRole("AGENT", "MANAGER", "CUSTOMER")

                        // Staff
                        .requestMatchers(HttpMethod.GET, "/staff").hasAnyRole("AGENT", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/admin/staff").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/staffs/**").hasAnyRole("AGENT", "MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/staffs/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/staffs/**").hasAnyRole("MANAGER", "ADMIN")

                        // Users
                        .requestMatchers(HttpMethod.GET, "/user", "/api/users/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/users/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/users/**").hasAnyRole("ADMIN")

                        // Vehicles
                        .requestMatchers(HttpMethod.GET, "/vehicle").hasAnyRole("AGENT", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/vehicles/**").hasAnyRole("MANAGER", "AGENT")
                        .requestMatchers(HttpMethod.PUT, "/api/vehicles/**").hasAnyRole("MANAGER")

                        .anyRequest().hasRole("ADMIN")
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, HttpStatus.FORBIDDEN.value());
                            request.getRequestDispatcher("/error").forward(request, response);
                        })
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, HttpStatus.UNAUTHORIZED.value());
                            request.getRequestDispatcher("/error").forward(request, response);
                        })
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}