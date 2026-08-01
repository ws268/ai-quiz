package com.aiquiz.config;

import com.aiquiz.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .cors()
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/questions/page").permitAll()
                .antMatchers(HttpMethod.POST, "/api/questions/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/questions/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/questions/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.POST, "/api/classes").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/classes/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/classes/*/leave").hasRole("STUDENT")
                .antMatchers(HttpMethod.DELETE, "/api/classes/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.GET, "/api/classes/**").hasAnyRole("TEACHER", "STUDENT", "ADMIN")
                .antMatchers(HttpMethod.POST, "/api/classes/join").hasRole("STUDENT")
                .antMatchers(HttpMethod.POST, "/api/homeworks/*/start").authenticated()
                .antMatchers(HttpMethod.POST, "/api/homework-records/*/submit").authenticated()
                .antMatchers(HttpMethod.GET, "/api/homeworks/*/taking").authenticated()
                .antMatchers(HttpMethod.GET, "/api/homework-records/*/result").authenticated()
                .antMatchers(HttpMethod.GET, "/api/homeworks/pending").authenticated()
                .antMatchers(HttpMethod.POST, "/api/homeworks/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/homeworks/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/homeworks/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.GET, "/api/homeworks/**/review").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.GET, "/api/homeworks/**/wrong-stats").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers("/api/homeworks/**").authenticated()
                .antMatchers(HttpMethod.POST, "/api/exams/assign").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/exams/*/assign/*").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.GET, "/api/exams/*/assigned-classes").authenticated()
                .antMatchers(HttpMethod.GET, "/api/exams/pending").authenticated()
                .antMatchers(HttpMethod.POST, "/api/exams").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/exams").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/exams/**").hasAnyRole("TEACHER", "ADMIN")
                .antMatchers(HttpMethod.GET, "/api/exams/**").authenticated()
                .antMatchers("/api/homework-records/**").authenticated()
                .antMatchers("/api/profiles/**").authenticated()
                .anyRequest().authenticated();

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
