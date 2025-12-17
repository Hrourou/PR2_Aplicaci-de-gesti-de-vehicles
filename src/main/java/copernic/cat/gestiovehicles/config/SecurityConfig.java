package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // De momento desactivamos CSRF para facilitar el login
                .csrf(csrf -> csrf.disable())
                // Rutas públicas
                .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/vehicles/login",
                        "/css/**",
                        "/js/**"
                ).permitAll()
                .anyRequest().authenticated()
                )
                // Login con formulario propio
                .formLogin(form -> form
                .loginPage("/vehicles/login")
                .loginProcessingUrl("/vehicles/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .passwordParameter("password")
                .defaultSuccessUrl("/vehicles/nou", true)
                .failureUrl("/vehicles/login?error=true")
                .permitAll()
                )
                // Logout
                .logout(logout -> logout
                .logoutUrl("/vehicles/logout")
                .logoutSuccessUrl("/vehicles/login")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

}
