package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                // RUTAS PÚBLICAS
                .requestMatchers(
                        "/",
                        "/vehicles",
                        "/vehicles/**",
                        "/vehicles/login",
                        "/css/**",
                        "/js/**",
                        "/img/**"
                ).permitAll()
                .requestMatchers("/incidencies/**").hasAnyRole("AGENT", "ADMIN")
                // TODO LO DEMÁS
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/vehicles/login")
                .loginProcessingUrl("/vehicles/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/vehicles/nou", true)
                .failureUrl("/vehicles/login?error=true")
                .permitAll()
                )
                .logout(logout -> logout
                .logoutUrl("/vehicles/logout")
                .logoutSuccessUrl("/vehicles")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
