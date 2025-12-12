package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author bharr
 */
@Service
public class AuthService {

    @Autowired
    private UsuariRepository usuariRepo;

    public Usuaris login(String email, String password) {
        Usuaris user = usuariRepo.findByEmail(email);

        if (user == null) return null;

        // PER ARA: sense BCrypt fins que tinguis registre implementat
        if (!user.getPassword().equals(password)) return null;

        return user;
    }
}

