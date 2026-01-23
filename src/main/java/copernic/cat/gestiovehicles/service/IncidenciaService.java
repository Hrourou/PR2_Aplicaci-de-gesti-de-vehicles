package copernic.cat.gestiovehicles.service;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.EstatIncidencia;
import copernic.cat.gestiovehicles.model.Incidencia;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface IncidenciaService {

    Incidencia abrirIncidencia(Incidencia incidencia, List<MultipartFile> files) throws Exception;

    Incidencia tancarIncidencia(Long idIncidencia, Double costFinal);


    Incidencia modificarIncidencia(Long incidenciaId, Incidencia dadesNovas, List<MultipartFile> files) throws Exception;
// en IncidenciaService.java

    void eliminarFotoDeIncidencia(Long incidenciaId, Long fotoId);
    
     List<Incidencia> filtrarIncidencies(String matricula,
                                         String localitzacioCodiPostal,
                                         String dniClient,
                                         EstatIncidencia estat);

}
