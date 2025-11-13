package com.bank.uploadapi.controller;

import com.bank.uploadapi.entity.FileMetadata;
import com.bank.uploadapi.service.FileService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * Upload endpoint (accepts form-data: file + template)
     */
    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") org.springframework.web.multipart.MultipartFile file,
                                    @RequestParam("template") String template) {
        try {
            String t = template == null ? "" : template.toLowerCase();
            if (!("payments".equalsIgnoreCase(t)
                    || "invoice".equalsIgnoreCase(t)
                    || "transactions".equalsIgnoreCase(t))) {
                return ResponseEntity.badRequest().body("Invalid template type");
            }

            FileMetadata meta = fileService.store(file, t);
            System.out.println("UPLOAD: template=" + t + " file=" + meta.getFileName());
            return ResponseEntity.ok(meta);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Upload failed: " + e.getMessage());
        }
    }

    /**
     * ✅ Download DECRYPTED CSV file
     */
    @GetMapping("/download/{template}")
    public ResponseEntity<?> downloadDecrypted(@PathVariable String template) {
        try {
            String t = template.toLowerCase();
            byte[] data = fileService.loadAndDecrypt(t);

            FileMetadata meta = fileService.getMetadata(t).orElse(null);
            String filename = (meta != null && meta.getFileName() != null)
                    ? meta.getFileName()
                    : t + ".csv";

            if (!filename.toLowerCase().endsWith(".csv")) {
                filename = filename + ".csv";
            }

            System.out.println("DOWNLOAD (decrypted): template=" + t + " filename=" + filename);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(404).body("Download failed: " + e.getMessage());
        }
    }

    /**
     * 🔒 Download ENCRYPTED file (.enc)
     */
    @GetMapping("/download-enc/{template}")
    public ResponseEntity<?> downloadEncrypted(@PathVariable String template) {
        try {
            String t = template.toLowerCase();
            File file = new File("uploads", t + ".enc");

            if (!file.exists()) {
                return ResponseEntity.status(404).body("Encrypted file not found for template: " + t);
            }

            byte[] encryptedData = Files.readAllBytes(file.toPath());
            String filename = t + ".enc";

            System.out.println("DOWNLOAD (encrypted): " + file.getAbsolutePath());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(encryptedData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Download encrypted failed: " + e.getMessage());
        }
    }

    /**
     * Preview first 20 lines (decrypted text)
     */
    @GetMapping("/view/{template}")
    public ResponseEntity<?> view(@PathVariable String template) {
        try {
            String t = template.toLowerCase();
            byte[] data = fileService.loadAndDecrypt(t);
            String text = new String(data, StandardCharsets.UTF_8);

            String[] linesAll = text.replace("\r\n", "\n").split("\n");
            List<String> lines = new ArrayList<>();
            int max = Math.min(linesAll.length, 20);
            for (int i = 0; i < max; i++) {
                if (!linesAll[i].trim().isEmpty()) lines.add(linesAll[i]);
            }

            System.out.println("VIEW: " + t + " rows=" + lines.size());
            return ResponseEntity.ok(lines);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("View failed: " + e.getMessage());
        }
    }
}
