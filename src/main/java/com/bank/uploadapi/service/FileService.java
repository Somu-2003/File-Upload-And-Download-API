package com.bank.uploadapi.service;

import com.bank.uploadapi.entity.FileMetadata;
import com.bank.uploadapi.repository.FileMetadataRepository;
import com.bank.uploadapi.util.CryptoUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class FileService {

    private final FileMetadataRepository repository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.aes.key}")
    private String aesKey;

    @Value("${app.aes.iv}")
    private String aesIv;

    public FileService(FileMetadataRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void initUploadDir() {
        if (uploadDir == null || uploadDir.trim().isEmpty()) {
            uploadDir = "uploads";
        }
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            System.out.println(" Created upload directory: " + dir.getAbsolutePath() + " = " + created);
        } else {
            System.out.println(" Upload directory exists: " + dir.getAbsolutePath());
        }
    }

    /**
     * Encrypts and stores the uploaded CSV file (overwrites previous).
     */
    public FileMetadata store(MultipartFile multipartFile, String template) throws Exception {
        if (multipartFile.isEmpty()) {
            throw new IOException("Uploaded file is empty");
        }

        byte[] bytes = multipartFile.getBytes();
        String checksum = CryptoUtil.md5(bytes);
        byte[] encrypted = CryptoUtil.encrypt(bytes, aesKey, aesIv);

        // save encrypted file with .enc extension; original filename kept in metadata (should be .csv)
        File out = new File(uploadDir, template.toLowerCase() + ".enc");
        Files.write(out.toPath(), encrypted);

        FileMetadata meta = repository.findByTemplate(template.toLowerCase()).orElse(new FileMetadata());
        meta.setTemplate(template.toLowerCase());
        meta.setFileName(multipartFile.getOriginalFilename());
        meta.setChecksum(checksum);
        meta.setSize(bytes.length);
        meta.setUploadedAt(LocalDateTime.now());

        repository.save(meta);

        System.out.println(" Encrypted and saved CSV for template: " + template);
        System.out.println("   -> Encrypted file path: " + out.getAbsolutePath());
        System.out.println("   -> Original name: " + multipartFile.getOriginalFilename());
        System.out.println("   -> File size: " + bytes.length + " bytes");
        System.out.println("   -> MD5 checksum: " + checksum);

        return meta;
    }

    public Optional<FileMetadata> getMetadata(String template) {
        return repository.findByTemplate(template.toLowerCase());
    }

    /**
     * Loads encrypted bytes, decrypts, and returns plaintext bytes (CSV bytes).
     */
    public byte[] loadAndDecrypt(String template) throws Exception {
        File f = new File(uploadDir, template.toLowerCase() + ".enc");
        if (!f.exists()) {
            throw new IOException("No encrypted file found for template: " + template);
        }

        System.out.println(" Decrypting file: " + f.getAbsolutePath());
        byte[] enc = Files.readAllBytes(f.toPath());
        byte[] decrypted = CryptoUtil.decrypt(enc, aesKey, aesIv);
        System.out.println(" Successfully decrypted CSV for template: " + template);
        return decrypted;
    }
}
