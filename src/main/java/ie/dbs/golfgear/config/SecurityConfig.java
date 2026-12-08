package ie.dbs.golfgear.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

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

                        // Read-only API access for authenticated users
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/bookings",
                                "/api/bookings/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // Creating bookings through the API
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/bookings",
                                "/api/bookings/**"
                        ).hasRole("ADMIN")

                        // Updating bookings through the API
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/bookings",
                                "/api/bookings/**"
                        ).hasRole("ADMIN")

                        // Partial updates through the API
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/bookings",
                                "/api/bookings/**"
                        ).hasRole("ADMIN")

                        // Deleting bookings through the API
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/bookings",
                                "/api/bookings/**"
                        ).hasRole("ADMIN")


                        // Administrator-only area
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // All other pages require authentication
                        .anyRequest().authenticated()
                )

                // Temporary default Spring Security login page
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/equipment", true)
                        .permitAll()
                )

                // Standard logout
                .logout(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}