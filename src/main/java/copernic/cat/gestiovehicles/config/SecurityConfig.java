package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final LoginSuccessHandler loginSuccessHandler;

    public SecurityConfig(LoginSuccessHandler loginSuccessHandler) {
        this.loginSuccessHandler = loginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/",
                        "/vehicles",
                        "/vehicles/**",
                        "/vehicles/login",
                        "/css/**",
                        "/js/**",
                        "/img/**"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/vehicles/login")
                .loginProcessingUrl("/vehicles/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(loginSuccessHandler) 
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


