package copernic.cat.gestiovehicles.repository;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Usuaris;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UsuariRepository extends JpaRepository<Usuaris, Long> {
    Usuaris findByEmail(String email);
    boolean existsByEmail(String email);
}


