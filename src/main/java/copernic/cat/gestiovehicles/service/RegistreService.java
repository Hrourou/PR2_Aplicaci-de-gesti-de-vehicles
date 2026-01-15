/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.dto.RegistreClientDto;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Usuaris.Rol;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author orjon
 */
@Service
public class RegistreService {

    private final UsuariRepository usuarisRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistreService(UsuariRepository usuarisRepository, PasswordEncoder passwordEncoder) {
        this.usuarisRepository = usuarisRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registrarClient(RegistreClientDto dto) {
        String email = dto.getEmail().trim().toLowerCase();

        if (usuarisRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Aquest email ja està registrat");
        }

        Client client = new Client();
        client.setNom(dto.getNom().trim());
        client.setEmail(email);
        client.setPassword(passwordEncoder.encode(dto.getPassword()));
        client.setRol(Rol.CLIENT); // o el enum exacto que tengas
        client.setTelefon(dto.getTelefon().trim());
        client.setEstatValidacio(Usuaris.EstatValidacio.PENDENT);
        client.setEnabled(false);

        usuarisRepository.save(client); // guarda en JOINED (usuaris + clients)
    }
}
