/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;
import copernic.cat.gestiovehicles.mongo.ClientImageDocument;
import copernic.cat.gestiovehicles.service.ClientImageService;
import java.util.Optional;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 *
 * @author orjon
 */
@Controller
public class ClientImageController {

    private final ClientImageService clientImageService;

    public ClientImageController(ClientImageService clientImageService) {
        this.clientImageService = clientImageService;
    }

    @GetMapping("/clients/image/{id}")
    public ResponseEntity<byte[]> getClientImage(@PathVariable String id) {

        Optional<ClientImageDocument> opt = clientImageService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ClientImageDocument doc = opt.get();

        // Content-Type seguro
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (doc.getContentType() != null && !doc.getContentType().isBlank()) {
            try {
                mediaType = MediaType.parseMediaType(doc.getContentType());
            } catch (Exception ignored) {
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.noCache())
                .body(doc.getData());
    }
}
