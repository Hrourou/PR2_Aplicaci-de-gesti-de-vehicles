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

    // Repositorio para operaciones CRUD
    private final AgentRepository agentRepository;
    // Encoder para cifrar
    private final PasswordEncoder passwordEncoder;
    private final LocalitzacioRepository localitzacioRepository;

    // Inyección de dependencias por constructor
    public AgentService(AgentRepository agentRepository,
            PasswordEncoder passwordEncoder,
            LocalitzacioRepository localitzacioRepository) {
        this.agentRepository = agentRepository;
        this.passwordEncoder = passwordEncoder;
        this.localitzacioRepository = localitzacioRepository;
    }

    // SOLO PARA ALTA
    public Agent crear(Agent agent) {
        //sin espacios y en mayúsculas
        String dni = agent.getDni().trim().toUpperCase();
        agent.setDni(dni);
        // Comprueba si ya existe un agente con ese DNI
        if (agentRepository.existsById(dni)) {
            throw new IllegalArgumentException("dni_existe");
        }
        // Comprueba si ya existe un agente con ese email
        if (agentRepository.existsByEmailIgnoreCase(agent.getEmail().trim())) {
            throw new IllegalArgumentException("email_existe");
        }
        // Validación y cifrar contraseña
        if (agent.getPassword() != null && !agent.getPassword().isBlank()) {
            if (agent.getPassword().length() < 8) {
                throw new IllegalArgumentException("password_corta");
            }
            // Comprueba si ya existe un agente con ese email
            agent.setPassword(passwordEncoder.encode(agent.getPassword()));
        }
        // set rol i activarlo i validarlo automaticamente
        agent.setRol(Usuaris.Rol.AGENT);
        agent.setEnabled(true);
        agent.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);
        //guardar en DB
        return agentRepository.save(agent);
    }

    // SOLO PARA MODIFICAR
    public Agent actualitzar(Agent agent) {
        // NO tocar rol

        return agentRepository.save(agent);
    }

    //reotornar la llista completa de agents
    public List<Agent> llistarAgents() {
        return agentRepository.findAll();
    }
    // eliminar un agent per dni

    public void eliminar(String dni) {
        //cercar per dni
        Agent agent = agentRepository.findById(dni.trim().toUpperCase())
                .orElseThrow();

        // si el agent te localizacion
        if (agent.getLocalitzacio() != null) {
            Localitzacio loc = agent.getLocalitzacio();
            //libera la localizacio
            loc.setAgentAssignat(null);
            agent.setLocalitzacio(null);
            // guardar
            localitzacioRepository.save(loc);
            agentRepository.save(agent);
        }
        //eliminar el agent 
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

    // devuelve una contraseña cifrada
    public String encodePassword(String raw) {
        return passwordEncoder.encode(raw);
    }

    // comprobar si el email existe en otro agent
    public boolean existeEmailDeOtro(String email, String dniActual) {
        return agentRepository.existsByEmailIgnoreCaseAndDniNot(
                email.trim(),
                dniActual.trim().toUpperCase()
        );
    }

}
