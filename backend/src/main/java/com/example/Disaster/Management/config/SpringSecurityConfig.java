package com.example.Disaster.Management.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.example.Disaster.Management.Services.UserDetailedService;
@Configuration
@EnableWebSecurity
public class SpringSecurityConfig {

    @Autowired
    UserDetailedService userDeatiledService;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF for simplicity, enable it for production
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                ).oauth2Login(auth-> auth
                        .loginPage("http://localhost:5173/")
                        .defaultSuccessUrl("http://localhost:5173/user-dash", true)
                )
                .formLogin(login -> login
                        .loginPage("http://localhost:5173/")
                        .defaultSuccessUrl("http://localhost:5173/admin-home", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout") // Logout endpoint
                        .logoutSuccessUrl("/test/t/login?logout") // Redirect after logout
                        .invalidateHttpSession(true) // Invalidate session
                        .clearAuthentication(true) // Clear authentication
                        .deleteCookies("JSESSIONID") // Clear cookies
                        .permitAll()
                );

        return http.build();
    }

//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(AbstractHttpConfigurer::disable) // disable CSRF for Postman/API testing
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/api/**").permitAll()  // ✅ Allow all API requests
//                        .requestMatchers("/", "/login", "/logout", "/error").permitAll()
//                        .anyRequest().authenticated()           // Everything else requires login
//                )
//                .oauth2Login(auth -> auth
//                        .loginPage("http://localhost:5173/")   // React login page
//                        .defaultSuccessUrl("http://localhost:5173/home", true)
//                )
//                .formLogin(login -> login
//                        .loginPage("/") // Your login endpoint
//                        .defaultSuccessUrl("/users/") // Redirect after login
//                        .permitAll()
//                )
//                .logout(logout -> logout
//                        .logoutUrl("/logout")
//                        .logoutSuccessUrl("/test/t/login?logout")
//                        .invalidateHttpSession(true)
//                        .clearAuthentication(true)
//                        .deleteCookies("JSESSIONID")
//                        .permitAll()
//                );
//
//        return http.build();
//    }


    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .build();

    }

    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth
                .userDetailsService(userDeatiledService) // Use CustomUserDetailsService
                .passwordEncoder(passwordEncoder());          // Use BCrypt for encoding passwords
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
