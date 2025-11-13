package com.bank.uploadapi.repository;

import com.bank.uploadapi.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, String> {
    Optional<FileMetadata> findByTemplate(String template);
}