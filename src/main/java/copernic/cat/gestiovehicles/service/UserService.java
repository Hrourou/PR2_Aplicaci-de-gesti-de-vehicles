package copernic.cat.gestiovehicles.service;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.dto.ClientEditDto;
import copernic.cat.gestiovehicles.dto.PasswordChangeDto;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    @Autowired
    private UsuariRepository usuariRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Usuaris buscarPerEmail(String email) {
        return usuariRepository.findByEmail(email);
    }

    @Transactional
    public void actualitzarPerfilClient(String email, ClientEditDto dto) {
        Usuaris usuari = usuariRepository.findByEmail(email);
        
        // Actualizar datos comunes
        usuari.setNom(dto.getNom());
        
        // Si es un Cliente, actualizamos datos específicos
        if (usuari instanceof Client) {
            Client client = (Client) usuari;
            client.setAdrecaDomicili(dto.getAdrecaDomicili());
            client.setTelefon(dto.getTelefon());
            client.setNumeroTargeta(dto.getNumeroTargeta());
            client.setTipusLlicencia(dto.getTipusLlicencia());
            client.setCaducitatDocument(dto.getCaducitatDocument());
            client.setCaducitatLlicencia(dto.getCaducitatLlicencia());
            client.setNacionalitat(dto.getNacionalitat());
            client.setCognoms(dto.getCognoms());
        }
        
        usuariRepository.save(usuari);
    }

    @Transactional
    public void canviarPassword(String email, PasswordChangeDto dto) throws Exception {
        Usuaris usuari = usuariRepository.findByEmail(email);

        // 1. Verificar password actual
        if (!passwordEncoder.matches(dto.getCurrentPassword(), usuari.getPassword())) {
            throw new Exception("La contrasenya actual no és correcta");
        }

        // 2. Verificar coincidencia nueva
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new Exception("La nova contrasenya i la confirmació no coincideixen");
        }

        // 3. Guardar hash
        usuari.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        usuariRepository.save(usuari);
    }
}
