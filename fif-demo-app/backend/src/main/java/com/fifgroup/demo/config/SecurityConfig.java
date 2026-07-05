package com.fifgroup.demo.config;
import com.fifgroup.demo.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
@Configuration @EnableWebSecurity
public class SecurityConfig {
    @Bean public JwtAuthFilter jwtAuthFilter() { return new JwtAuthFilter(); }
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception { return config.getAuthenticationManager(); }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
            .authorizeRequests()
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/vulnerable/**").permitAll()
                .antMatchers("/api/demo/**").permitAll()
                .antMatchers("/api/motors").permitAll()
                .antMatchers("/api/kredit/**").permitAll()
                .antMatchers("/h2-console/**").permitAll()
                .antMatchers("/actuator/**").permitAll()
                .antMatchers("/", "/index.html", "/**/*.css", "/**/*.js", "/**/*.html").permitAll()
                // ⚠️ Endpoint "secure" di bawah ini TIDAK butuh login — perbaikannya ada di validasi/error
                // handling di controller, bukan di autentikasi. Harus permitAll SEBELUM rule authenticated()
                // di bawahnya, supaya request benar-benar sampai ke controller.
                .antMatchers("/api/secure/debug").permitAll()
                .antMatchers("/api/secure/search").permitAll()
                .antMatchers("/api/secure/reset-password").permitAll()
                .antMatchers("/api/secure/calculate").permitAll()
                .antMatchers("/api/secure/upload").permitAll()
                // Endpoint di bawah ini MEMANG butuh login sungguhan (pakai objek Authentication di controller)
                .antMatchers("/api/secure/kredit/**").authenticated()
                .antMatchers("/api/secure/user/profile").authenticated()
                .antMatchers("/api/secure/**").authenticated()
                .anyRequest().authenticated()
            .and().headers().frameOptions().disable();
        http.addFilterBefore(jwtAuthFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(Arrays.asList("*"));
        config.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
