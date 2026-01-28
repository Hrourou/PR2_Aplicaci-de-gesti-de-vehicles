/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AgentService {
    

    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;
    private final LocalitzacioRepository localitzacioRepository;

    public AgentService(AgentRepository agentRepository,
                    PasswordEncoder passwordEncoder,
                    LocalitzacioRepository localitzacioRepository) {
    this.agentRepository = agentRepository;
    this.passwordEncoder = passwordEncoder;
    this.localitzacioRepository = localitzacioRepository;
}

    // SOLO PARA ALTA
    public Agent crear(Agent agent) {

        String dni = agent.getDni().trim().toUpperCase();
        agent.setDni(dni);

        if (agentRepository.existsById(dni)) {
            throw new IllegalArgumentException("dni_existe");
        }

        if (agentRepository.existsByEmailIgnoreCase(agent.getEmail().trim())) {
            throw new IllegalArgumentException("email_existe");
        }

        if (agent.getPassword() != null && !agent.getPassword().isBlank()) {
            if (agent.getPassword().length() < 8) {
                throw new IllegalArgumentException("password_corta");
            }
            agent.setPassword(passwordEncoder.encode(agent.getPassword()));
        }

        agent.setRol(Usuaris.Rol.AGENT);
        agent.setEnabled(true);
        agent.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);

        return agentRepository.save(agent);
    }



    // ✅ SOLO PARA MODIFICAR
    public Agent actualitzar(Agent agent) {
        // NO tocar password
        // NO tocar rol
        // NO tocar enabled
        // NO tocar estatValidacio

        return agentRepository.save(agent);
    }

    public List<Agent> llistarAgents() {
        return agentRepository.findAll();
    }

public void eliminar(String dni) {

    Agent agent = agentRepository.findById(dni.trim().toUpperCase())
            .orElseThrow();

    
    if (agent.getLocalitzacio() != null) {
        Localitzacio loc = agent.getLocalitzacio();
        loc.setAgentAssignat(null);
        agent.setLocalitzacio(null);
        localitzacioRepository.save(loc);
        agentRepository.save(agent);
    }

    agentRepository.delete(agent);
}

    public Agent trobarPerDni(String dni) {
        return agentRepository.findById(dni.trim().toUpperCase()).orElse(null);
    }
    //per canviar  contraseña 
    public void actualitzarPassword(Agent agent, String passwordPlain) {
    agent.setPassword(passwordEncoder.encode(passwordPlain));
}
    public boolean existeEmail(String email) {
    return agentRepository.existsByEmailIgnoreCase(email.trim());
}

    public String encodePassword(String raw) {
        return passwordEncoder.encode(raw);
    }
    public boolean existeEmailDeOtro(String email, String dniActual) {
    return agentRepository.existsByEmailIgnoreCaseAndDniNot(
            email.trim(),
            dniActual.trim().toUpperCase()
    );
}


    
}


