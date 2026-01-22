/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;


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

    public GridFsResource obtenirFotoResource(String hexId) {
        GridFSFile gf = gridFsTemplate.findOne(
                org.springframework.data.mongodb.core.query.Query.query(
                        org.springframework.data.mongodb.core.query.Criteria.where("_id").is(new ObjectId(hexId))
                )
        );
        if (gf == null) {
            return null;
        }
        return gridFsOperations.getResource(gf);
    }
}
