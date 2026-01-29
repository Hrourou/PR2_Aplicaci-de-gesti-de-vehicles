/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.core.io.Resource;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author orjon
 */
@Service
public class LliuramentFotoService {

    private final GridFsTemplate gridFsTemplate;
    private final GridFsOperations gridFsOperations;

    public LliuramentFotoService(GridFsTemplate gridFsTemplate, GridFsOperations gridFsOperations) {
        this.gridFsTemplate = gridFsTemplate;
        this.gridFsOperations = gridFsOperations;
    }

    public String guardarFoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        try (InputStream is = file.getInputStream()) {
            ObjectId id = gridFsTemplate.store(
                    is,
                    file.getOriginalFilename(),
                    file.getContentType()
            );
            return id.toHexString();
        } catch (Exception e) {
            throw new RuntimeException("No s'ha pogut guardar la foto a Mongo", e);
        }
    }

    // ✅ NUEVO: guardar varias fotos y devolver sus ids
    public List<String> guardarFotos(MultipartFile[] files) {
        List<String> ids = new ArrayList<>();
        if (files == null || files.length == 0) {
            return ids;
        }

        for (MultipartFile f : files) {
            if (f == null || f.isEmpty()) {
                continue;
            }
            String id = guardarFoto(f);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }

    public GridFSFile trobarFitxerPerId(String fotoId) {
        ObjectId oid = new ObjectId(fotoId);
        return gridFsTemplate.findOne(query(where("_id").is(oid)));
    }

    public Resource obtenirResource(GridFSFile file) {
        return gridFsOperations.getResource(file);
    }

    public String obtenirContentType(GridFSFile file) {
        String ct = (file.getMetadata() != null) ? file.getMetadata().getString("_contentType") : null;
        return (ct != null && !ct.isBlank()) ? ct : "image/jpeg";
    }
}
