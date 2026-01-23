/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.mongo;

import org.springframework.data.annotation.Id;
import java.time.LocalDateTime;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 *
 * @author orjon
 */
@Document(collection = "HistoricIncidencies")
public class HistoricIncidencia {

    @Id
    private String id;

    private Long idIncidencia;
    private String matricula;
    private LocalDateTime dataHora;
    private String descripcio;
    private Double cost;
    private Long horesDurada;
    private boolean imputableClient;
    private LocalDateTime dataInici;
    private LocalDateTime dataFi;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getIdIncidencia() {
        return idIncidencia;
    }

    public void setIdIncidencia(Long idIncidencia) {
        this.idIncidencia = idIncidencia;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }

    public Long getHoresDurada() {
        return horesDurada;
    }

    public void setHoresDurada(Long horesDurada) {
        this.horesDurada = horesDurada;
    }

    public boolean isImputableClient() {
        return imputableClient;
    }

    public void setImputableClient(boolean imputableClient) {
        this.imputableClient = imputableClient;
    }

    public LocalDateTime getDataInici() {
        return dataInici;
    }

    public void setDataInici(LocalDateTime dataInici) {
        this.dataInici = dataInici;
    }

    public LocalDateTime getDataFi() {
        return dataFi;
    }

    public void setDataFi(LocalDateTime dataFi) {
        this.dataFi = dataFi;
    }

}
