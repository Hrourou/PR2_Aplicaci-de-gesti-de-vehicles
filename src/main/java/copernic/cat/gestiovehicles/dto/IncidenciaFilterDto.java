package copernic.cat.gestiovehicles.dto;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.EstatIncidencia;

public class IncidenciaFilterDto {
    private String matricula;
    private String localitzacioCodiPostal; // en tu proyecto parece String
    private String dniClient;
    private EstatIncidencia estat;

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getLocalitzacioCodiPostal() { return localitzacioCodiPostal; }
    public void setLocalitzacioCodiPostal(String localitzacioCodiPostal) { this.localitzacioCodiPostal = localitzacioCodiPostal; }

    public String getDniClient() { return dniClient; }
    public void setDniClient(String dniClient) { this.dniClient = dniClient; }

    public EstatIncidencia getEstat() { return estat; }
    public void setEstat(EstatIncidencia estat) { this.estat = estat; }
}
