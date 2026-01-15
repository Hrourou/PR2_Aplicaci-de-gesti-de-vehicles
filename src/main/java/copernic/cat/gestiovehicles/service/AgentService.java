/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

/**
 *
 * @author HAMZA
 */
public class AgentService {
    private final AgentRepository agentRepository;

    public AgentService(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    public Agent guardar(Agent agent) {
        return agentRepository.save(agent);
    }
    public List<Agent> llistarAgents() {
        return agentRepository.findAll();
    }
    public void eliminar(Long id) {
    agentRepository.deleteById(id);
}
    public Agent trobarPerId(Long id) {
    return agentRepository.findById(id).orElse(null);
}

    public Agent buscarPerDni(String dni) {
    return agentRepository.findByDni(dni);
}


    public List<Agent> llistar() {
        return agentRepository.findAll();
    }
    public Agent buscarPerId(Long id) {
    return agentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Agent no trobat"));
}

}





