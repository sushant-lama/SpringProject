package com.quickplants.quickplants.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.quickplants.quickplants.service.UserService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService; // inject constructor-based
    }

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Authentication provider - connects UserService with password encoder
    @Bean
    DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    // Authentication manager bean
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Main security configuration
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Configure authorization rules
            .authorizeHttpRequests(authz -> authz
                // Public pages - accessible to everyone
                .requestMatchers("/", "/home", "/uploads/**", "/buytest", "/plants", "/cart/**", "/checkout/**","/plants/**", "/register", "/login", "/css/**", "/js/**", "/images/**").permitAll()
                
                // Customer pages - require CUSTOMER or ADMIN role
                .requestMatchers("/customer/**", "/orders/**", "/profile/**").hasAnyRole("CUSTOMER", "ADMIN")
                
                // Admin pages - require ADMIN role only
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            
            // Configure login
            .formLogin(form -> form
                .loginPage("/login")           // Custom login page
                .loginProcessingUrl("/login")  // URL that processes login
                .defaultSuccessUrl("/home", true) // Where to go after successful login
                .failureUrl("/login?error=true") // Where to go after failed login
                .usernameParameter("username") // Name of username field
                .passwordParameter("password") // Name of password field
                .permitAll()
            )
            
            // Configure logout
            .logout(logout -> logout
                .logoutUrl("/logout")          // URL to trigger logout
                .logoutSuccessUrl("/login?logout=true") // Where to go after logout
                .invalidateHttpSession(true)  // Invalidate session
                .deleteCookies("JSESSIONID")  // Delete session cookie
                .permitAll()
            )
            
            // Configure session management
            .sessionManagement(session -> session
                .maximumSessions(1)          // Only one session per user
                .maxSessionsPreventsLogin(false) // Allow new login to kick out old session
            )
            
            // Disable CSRF for simplicity (enable in production)
            .csrf(csrf -> csrf.disable());
        
        return http.build();
    }

}