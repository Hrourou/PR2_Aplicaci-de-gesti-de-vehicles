/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.mongo.ClientImageDocument;
import copernic.cat.gestiovehicles.mongo.ClientImageRepository;
import java.io.IOException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author orjon
 */
@Service
public class ClientImageService {

    private final ClientImageRepository repo;

    public ClientImageService(ClientImageRepository repo) {
        this.repo = repo;
    }

    // Guarda una imagen en Mongo y devuelve el id generado (String).
    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        ClientImageDocument doc = new ClientImageDocument();
        doc.setFilename(file.getOriginalFilename());
        doc.setContentType(file.getContentType());
        doc.setSize(file.getSize());
        doc.setData(file.getBytes());

        ClientImageDocument saved = repo.save(doc);
        return saved.getId();
    }

    public String saveImage(byte[] data, String contentType) {
        ClientImageDocument doc = new ClientImageDocument();
        doc.setData(data);
        doc.setContentType(contentType);
        ClientImageDocument saved = repo.save(doc);
        return saved.getId();
    }

    public Optional<ClientImageDocument> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return repo.findById(id);
    }

    public void deleteById(String id) {
        if (id == null || id.isBlank()) {
            return;
        }
        repo.deleteById(id);
    }
}
