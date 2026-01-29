package copernic.cat.gestiovehicles.service;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuariRepository usuariRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Usuaris usuari = usuariRepository.findByEmail(email);

        if (usuari == null) {
            throw new UsernameNotFoundException("Usuari no trobat");
        }

        return User.withUsername(usuari.getEmail())
                .password(usuari.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + usuari.getRol().name())))
                .disabled(!usuari.isEnabled())
                .build();

    }
}
