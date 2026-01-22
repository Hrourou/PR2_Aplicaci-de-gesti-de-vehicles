package copernic.cat.gestiovehicles.service;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("vehicleSecurity")
public class VehicleSecurity {

    private final VehicleRepository vehicleRepository;
    private final UsuariRepository usuariRepository;

    public VehicleSecurity(VehicleRepository vehicleRepository, UsuariRepository usuariRepository) {
        this.vehicleRepository = vehicleRepository;
        this.usuariRepository = usuariRepository;
    }

    /**
     * Devuelve true si el usuario autenticado es un Agent y la localitzacio del agent
     * coincide con la localitzacio del vehicle (por matrícula).
     */
    public boolean esDeLaSevaLocalitzacio(Authentication authentication, String matricula) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        String username = authentication.getName();
        Usuaris usuari = usuariRepository.findByEmail(username);
        if (!(usuari instanceof Agent)) {
            return false;
        }

        Agent agent = (Agent) usuari;
        if (agent.getLocalitzacio() == null) {
            return false;
        }

        Vehicle v = vehicleRepository.findById(matricula.toUpperCase()).orElse(null);
        if (v == null || v.getLocalitzacio() == null) {
            return false;
        }

        return agent.getLocalitzacio().getCodiPostal()
                .equals(v.getLocalitzacio().getCodiPostal());
    }
}
