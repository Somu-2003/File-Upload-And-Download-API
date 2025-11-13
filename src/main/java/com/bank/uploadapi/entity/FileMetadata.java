package com.bank.uploadapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "file_metadata")
public class FileMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String template;
    private String fileName;
    private String checksum;
    private long size;
    private LocalDateTime uploadedAt;

    //  Default constructor
    public FileMetadata() {}

    // Parameterized constructor
    public FileMetadata(Long id, String template, String fileName, String checksum, long size, LocalDateTime uploadedAt) {
        this.id = id;
        this.template = template;
        this.fileName = fileName;
        this.checksum = checksum;
        this.size = size;
        this.uploadedAt = uploadedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    @Override
    public String toString() {
        return "FileMetadata{" +
                "id=" + id +
                ", template='" + template + '\'' +
                ", fileName='" + fileName + '\'' +
                ", checksum='" + checksum + '\'' +
                ", size=" + size +
                ", uploadedAt=" + uploadedAt +
                '}';
    }
}
