/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import com.mongodb.client.gridfs.model.GridFSFile;
import copernic.cat.gestiovehicles.service.LliuramentFotoService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author orjon
 */
@Controller
@RequestMapping("/reserves")
public class ReservaFotoController {

    private final LliuramentFotoService fotoService;

    public ReservaFotoController(LliuramentFotoService fotoService) {
        this.fotoService = fotoService;
    }

    @GetMapping("/lliurament-foto/{id}")
    @ResponseBody
    public ResponseEntity<?> veureFoto(@PathVariable String id) {

        GridFSFile file = fotoService.trobarFitxerPerId(id);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Resource res = fotoService.obtenirResource(file);
            String ct = fotoService.obtenirContentType(file);
            if (ct == null || ct.isBlank()) {
                ct = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(ct))
                    .body(new InputStreamResource(res.getInputStream()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error llegint foto");
        }
    }
}
