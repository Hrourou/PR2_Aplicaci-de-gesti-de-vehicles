/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.service.LliuramentFotoService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.mongodb.gridfs.GridFsResource;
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
        GridFsResource res = fotoService.obtenirFotoResource(id);
        if (res == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            String ct = (res.getContentType() != null) ? res.getContentType() : "application/octet-stream";
            return ResponseEntity.ok()
                    .header("Content-Type", ct)
                    .body(new InputStreamResource(res.getInputStream()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error llegint foto");
        }
    }
}
