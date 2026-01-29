package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationProvider.class);

    private final UserDetailsService userDetailsService;

    @Autowired
    private UsuariRepository usuariRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    public CustomAuthenticationProvider(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String rawPassword = (authentication.getCredentials() == null) ? "" : authentication.getCredentials().toString();

        logger.debug("Autenticación iniciada para username='{}' (password length={})",
                username, rawPassword.length());

        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(username);
            logger.debug("Usuario cargado desde UserDetailsService: username='{}', authorities={}",
                    username, user.getAuthorities());
        } catch (UsernameNotFoundException ex) {
            // usuario no encontrado
            logger.warn("Intento de login con usuario no encontrado: {}", username);
            throw new BadCredentialsException("Credenciales incorrectas");
        } catch (Exception ex) {
            // error inesperado al cargar usuario
            logger.error("Error cargando usuario '{}': {}", username, ex.getMessage(), ex);
            throw new AuthenticationException("Error al autenticar") {};
        }

        // Comparación de contraseña (no mostramos la contraseña en logs)
        boolean matches = passwordEncoder.matches(rawPassword, user.getPassword());
        if (!matches) {
            logger.warn("Credenciales incorrectas para usuario '{}'. (password no coincide)", username);
            throw new BadCredentialsException("Credenciales incorrectas");
        }

        // Éxito de autenticación
        logger.info("Autenticación correcta para usuario '{}'", username);

        // No almacenar la contraseña sin necesidad en el token: ponemos credentials = null
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}

