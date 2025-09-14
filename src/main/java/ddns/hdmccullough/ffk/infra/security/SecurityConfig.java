package ddns.hdmccullough.ffk.infra.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity // enables @PreAuthorize, etc.
public class SecurityConfig {

  @Bean
  SecurityFilterChain api(HttpSecurity http) throws Exception {
    return http
      .csrf(csrf -> csrf.disable()) // stateless API
      .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(auth -> auth
        // OpenAPI / Swagger UI
        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
        // Actuator (tweak as you like)
        .requestMatchers("/actuator/health", "/actuator/info").permitAll()

        // Your public endpoints (optional)
        // .requestMatchers(HttpMethod.POST, "/auth/**").permitAll()

        // Everything else requires auth
        .anyRequest().authenticated()
      )
      // If you’ve enabled OAuth2 Resource Server, this expects a JWK set or issuer URI in properties
      .oauth2ResourceServer(oauth -> oauth.jwt(org.springframework.security.config.Customizer.withDefaults()))
      .build();
  }
}
