package com.shubham.ingestionapi.controller;

import com.shubham.ingestionapi.service.IngestionApiService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class IngestionApiController {

    private final IngestionApiService ingestionApiService;

    // Constructor-based dependency injection
    public IngestionApiController(IngestionApiService ingestionApiService) {
        this.ingestionApiService=ingestionApiService;
    }

    @PostMapping(value="/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {

        if(file==null || file.isEmpty()){
            throw new IllegalArgumentException("File must not be empty");
        }

        ingestionApiService.processFile(file);
        return ResponseEntity.status(202).body("Accepted for processing");
    }







}
