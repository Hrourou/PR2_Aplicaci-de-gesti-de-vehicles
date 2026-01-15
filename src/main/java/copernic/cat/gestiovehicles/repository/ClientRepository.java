package copernic.cat.gestiovehicles.repository;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}

