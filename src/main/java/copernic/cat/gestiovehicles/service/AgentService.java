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
public class AgentService {

    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    public AgentService(AgentRepository agentRepository, PasswordEncoder passwordEncoder) {
        this.agentRepository = agentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Agent guardar(Agent agent) {

        // PK
        if (agent.getDni() != null) {
            agent.setDni(agent.getDni().trim().toUpperCase());
        }

        // Password: SOLO codificar si parece venir en claro (alta)
        // Si en modificar envías password oculto ya codificado, NO lo recodifiques.
        if (agent.getPassword() != null && !agent.getPassword().isBlank()
                && !agent.getPassword().startsWith("{bcrypt}") // por si usas delegating encoder
                && !agent.getPassword().startsWith("$2a$") && !agent.getPassword().startsWith("$2b$")
        ) {
            agent.setPassword(passwordEncoder.encode(agent.getPassword()));
        }

        // Agente SIEMPRE activo y aceptado
        agent.setRol(Usuaris.Rol.AGENT);
        agent.setEnabled(true);
        agent.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);

        return agentRepository.save(agent);
    }

    public List<Agent> llistarAgents() {
        return agentRepository.findAll();
    }

    public void eliminar(String dni) {
        agentRepository.deleteById(dni.trim().toUpperCase());
    }

    public Agent trobarPerDni(String dni) {
        return agentRepository.findById(dni.trim().toUpperCase()).orElse(null);
    }
}