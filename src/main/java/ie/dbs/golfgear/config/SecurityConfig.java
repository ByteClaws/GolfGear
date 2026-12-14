package ie.dbs.golfgear.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public pages and static resources
                        .requestMatchers(
                                "/",
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        // Equipment management pages: ADMIN only
                        .requestMatchers(
                                HttpMethod.GET,
                                "/equipment/new",
                                "/equipment/*/edit"
                        ).hasRole("ADMIN")

                        // Equipment catalogue and details: USER and ADMIN
                        .requestMatchers(
                                HttpMethod.GET,
                                "/equipment",
                                "/equipment/*"
                        ).hasAnyRole("USER", "ADMIN")

                        // Equipment creation, update and deletion: ADMIN only
                        .requestMatchers(
                                "/equipment",
                                "/equipment/**"
                        ).hasRole("ADMIN")

                        // Confirming bookings: administrators only
                        .requestMatchers(
                                HttpMethod.POST,
                                "/bookings/*/confirm"
                        ).hasRole("ADMIN")

                        // Booking pages: users and administrators
                        .requestMatchers(
                                "/bookings",
                                "/bookings/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // REST API: administrators only
                        .requestMatchers(
                                "/api/bookings",
                                "/api/bookings/**"
                        ).hasRole("ADMIN")

                        // Administrator-only area
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // All remaining pages require authentication
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/equipment", true)
                        .permitAll()
                )

                .logout(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}