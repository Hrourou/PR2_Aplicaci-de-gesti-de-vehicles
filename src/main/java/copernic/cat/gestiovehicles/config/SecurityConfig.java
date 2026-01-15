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
                // ADMIN (primero, para que no lo pise nada)
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // PÚBLICO (solo lo necesario)
                .requestMatchers(
                        "/",
                        "/vehicles",
                        "/vehicles/login",
                        "/css/**",
                        "/js/**",
                        "/img/**",
                        "/vehicles/*/foto", // si quieres permitir ver fotos
                        "/registre"
                ).permitAll()
                // TODO LO DEMÁS REQUIERE LOGIN
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/vehicles/login")
                .loginProcessingUrl("/vehicles/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/vehicles", true)
                .failureHandler((request, response, exception) -> {
                    if (exception instanceof org.springframework.security.authentication.DisabledException) {
                        response.sendRedirect("/vehicles/login?disabled=true");
                    } else {
                        response.sendRedirect("/vehicles/login?bad=true");
                    }
                })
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
