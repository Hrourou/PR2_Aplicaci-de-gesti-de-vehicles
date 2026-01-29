package copernic.cat.gestiovehicles.repository;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Usuaris;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;



public interface UsuariRepository extends JpaRepository<Usuaris, String> {
    Usuaris findByEmail(String email);
    boolean existsByEmail(String email);
    List<Usuaris> findByRolAndEstatValidacio(Usuaris.Rol rol, Usuaris.EstatValidacio estatValidacio); 
    List<Usuaris> findByEnabledFalse();
    List<Usuaris> findByRolAndEnabledTrue(Usuaris.Rol rol);


}


