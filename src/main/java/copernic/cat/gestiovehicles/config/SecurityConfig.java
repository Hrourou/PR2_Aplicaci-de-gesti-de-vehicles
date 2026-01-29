package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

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
                        "/img/**",
                        "/registre"
                ).permitAll()
                .requestMatchers(
                        "/admin",
                        "/localitzacions/**",
                        "/admin/validacions/pendents"
                ).hasRole("ADMIN")
                .requestMatchers(
                        "/agent",
                        "/agents/**",
                        "/reserves/agent",
                        "/incidencies/**",
                        "/vehicles/nou",
                        "/admin/validacions/usuaris",
                        "/admin/clients/**"
                ).hasAnyRole("ADMIN", "AGENT")
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/vehicles/login")
                .loginProcessingUrl("/vehicles/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .failureUrl("/vehicles/login?error=true")
                .successHandler((request, response, authentication) -> {

                    authentication.getAuthorities().forEach(authority -> {
                        try {
                            switch (authority.getAuthority()) {
                                case "ROLE_ADMIN":
                                    response.sendRedirect("/admin");
                                    break;
                                case "ROLE_AGENT":
                                    response.sendRedirect("/agent");
                                    break;
                                case "ROLE_CLIENT":
                                    response.sendRedirect("/vehicles");
                                    break;
                                default:
                                    response.sendRedirect("/vehicles");
                            }
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                })
                .permitAll()
                )
                .logout(logout -> logout
                .logoutUrl("/vehicles/logout")
                .logoutSuccessUrl("/vehicles")
                .permitAll()
                );

        return http.build();
    }

}
