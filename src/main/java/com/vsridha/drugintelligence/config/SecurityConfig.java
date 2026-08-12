package com.vsridha.drugintelligence.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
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
	     SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	        http
	            .csrf(csrf -> csrf.disable())  // Disable for API, or configure properly
	            .authorizeHttpRequests(auth -> auth
	            	.requestMatchers("/api/admin/chroma/**").permitAll()
	                .requestMatchers("/api/drugs/v1/*").permitAll() 
	                .requestMatchers("/api/diagnostic/*").permitAll()
	                .requestMatchers("/api/*").permitAll()
	                .requestMatchers("/actuator/*").permitAll()// Public endpoints
	                .requestMatchers("/redis/cache/evict/admin/**").hasRole("ADMIN")           // Admin endpoints
	                .anyRequest().authenticated()
	            )
	            .httpBasic(Customizer.withDefaults());  // Or use JWT/OAuth2
	        
	        return http.build();
	    }
	    
	    @Bean
	     UserDetailsService userDetailsService() {
	        UserDetails admin = User.builder()
	            .username("admin")
	            .password(passwordEncoder().encode("admin123"))
	            .roles("ADMIN")  // This becomes ROLE_ADMIN internally
	            .build();
	        
	        UserDetails user = User.builder()
	            .username("user")
	            .password(passwordEncoder().encode("user123"))
	            .roles("USER")
	            .build();
	        
	        return new InMemoryUserDetailsManager(admin, user);
	    }
	    @Bean
	     PasswordEncoder passwordEncoder() {
	        return new BCryptPasswordEncoder();
	    }
	}
