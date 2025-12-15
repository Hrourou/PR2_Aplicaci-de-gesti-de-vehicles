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

        System.out.println("🟪 [AuthService] Buscando usuario por email: " + email);

        Usuaris user = usuariRepo.findByEmail(email); //Cridael repositori per trobar un usuari amb aquest email

        if (user == null) {
            System.out.println("Usuari no trobat");
            return null;
        }

        if (!user.getPassword().equals(password)) {
            System.out.println("Contrasenya incorrecta");
            return null;
        }

        System.out.println("Login correcte");
        return user;
    }

}

