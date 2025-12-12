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

        Usuaris user = usuariRepo.findByEmail(email);

        System.out.println("🟪 [AuthService] Resultado de findByEmail: " + user);

        if (user == null) {
            System.out.println("❌ [AuthService] Usuario no encontrado");
            return null;
        }

        System.out.println("🟨 [AuthService] Password BD: " + user.getPassword());
        System.out.println("🟨 [AuthService] Password enviada: " + password);

        if (!user.getPassword().equals(password)) {
            System.out.println("❌ [AuthService] Contraseña incorrecta");
            return null;
        }

        System.out.println("✅ [AuthService] Login correcto");
        return user;
    }

}

