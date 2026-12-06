package com.chitra.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;

@RestController
@RequestMapping("/api/v1")
public class DownloadController {
    private static final Logger log = LoggerFactory.getLogger(DownloadController.class);

    @Value("${artifact.dir:${ARTIFACT_DIR:./artifacts}}")
    private String artifactDir;

    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> downloadArtifact(@PathVariable("filename") String filename) {
        // Sanitize filename to avoid path traversal
        String safeName = new File(filename).getName();
        File file = new File(artifactDir, safeName);

        if (!file.exists() || !file.isFile()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Requested artifact not found.");
        }

        MediaType mediaType;
        if (safeName.endsWith(".pptx")) {
            mediaType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.presentationml.presentation");
        } else if (safeName.endsWith(".pdf")) {
            mediaType = MediaType.APPLICATION_PDF;
        } else {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + safeName + "\"")
                .body(resource);
    }
}
