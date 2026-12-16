package com.hariom.noticeboard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

@Configuration
public class SecurityConfig {

    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http
          .authorizeHttpRequests(a -> a
              .requestMatchers("/css/**", "/login", "/theme/**", "/error").permitAll()
              .requestMatchers("/admin/**").hasRole("ADMIN")
              .requestMatchers("/notices/new", "/notices/save", "/notices/*/edit", "/notices/*/delete")
                  .hasAnyRole("ADMIN", "PUBLISHER")
              .anyRequest().authenticated())
          .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
          .logout(l -> l.logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
          .sessionManagement(s -> s.sessionFixation(f -> f.migrateSession()))
          .headers(h -> h
              .contentSecurityPolicy(c -> c.policyDirectives(
                  "default-src 'self'; script-src 'none'; style-src 'self' 'unsafe-inline'; "
                + "img-src 'self' data:; frame-ancestors 'none'; form-action 'self'; base-uri 'none'"))
              .frameOptions(f -> f.deny())
              .referrerPolicy(r -> r.policy(ReferrerPolicy.SAME_ORIGIN))
              .httpStrictTransportSecurity(s -> s.includeSubDomains(true).maxAgeInSeconds(31536000)));
        // CSRF is enabled by default; Thymeleaf th:action adds the token automatically.
        // Cache-Control: no-store is also sent by default so sensitive pages never sit in browser cache.
        return http.build();
    }
}
