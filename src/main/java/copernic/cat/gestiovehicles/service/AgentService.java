/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service

/**
 *
 * @author HAMZA
 */
public class AgentService {
    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    public AgentService(AgentRepository agentRepository, PasswordEncoder passwordEncoder) {
        this.agentRepository = agentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Agent guardar(Agent agent) {
        if (agent.getPassword() != null && !agent.getPassword().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(agent.getPassword());
            agent.setPassword(encodedPassword);
        }
        
        // Asegúrate de asignar el ROL si no viene del formulario
        if (agent.getRol() == null) {
            agent.setRol(Usuaris.Rol.AGENT);
        }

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





