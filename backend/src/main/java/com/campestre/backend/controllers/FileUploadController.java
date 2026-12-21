package com.campestre.backend.controllers; // Ajusta a tu paquete

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/upload")
public class FileUploadController {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    private static final Set<String> ALLOWED_TYPES = Set.of(
        "image/jpeg", "image/png", "image/webp"
    );

    @PostMapping
    public ResponseEntity<?> subirImagen(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El archivo está vacío."));
        }

        if (file.getContentType() == null || !ALLOWED_TYPES.contains(file.getContentType())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Solo se permiten imágenes JPG, PNG o WebP."));
        }

        try {
            Path dirPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dirPath);

            String extension = obtenerExtension(file.getOriginalFilename());
            String nombreUnico = UUID.randomUUID() + extension;
            Path destino = dirPath.resolve(nombreUnico);

            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            String urlPublica = "http://localhost:8080/uploads/" + nombreUnico;
            return ResponseEntity.ok(Map.of("url", urlPublica));

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "No se pudo guardar la imagen."));
        }
    }

    private String obtenerExtension(String filename) {
        if (filename == null || !filename.contains(".")) return ".jpg";
        return filename.substring(filename.lastIndexOf(".")).toLowerCase();
    }
}
