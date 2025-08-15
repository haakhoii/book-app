package com.dev.file_service.repository;

import com.dev.file_service.dto.FileInfo;
import com.dev.file_service.entity.FileManagement;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Repository
public class FileRepository {
    @Value("${app.file.storage-dir}")
    String STORAGE_DIR;

    @Value("${app.file.download-prefix}")
    String URL_PREFIX;

    public FileInfo store(MultipartFile file) throws IOException {
        Path folder = Paths.get(STORAGE_DIR);
        Files.createDirectories(folder);

        String filenameExtension = StringUtils.getFilenameExtension(file.getOriginalFilename());

        String fileName = Objects.isNull(filenameExtension)
                ? UUID.randomUUID().toString()
                : UUID.randomUUID() + "." + filenameExtension;

        Path filePath = folder.resolve(fileName).normalize().toAbsolutePath();

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return FileInfo.builder()
                .name(fileName)
                .size(file.getSize())
                .contentType(file.getContentType())
                .md5Checksum(DigestUtils.md5DigestAsHex(file.getInputStream()))
                .path(filePath.toString())
                .url(URL_PREFIX + fileName)
                .build();
    }

    public Resource read(FileManagement fileManagement) throws IOException {
        byte[] data = Files.readAllBytes(Path.of(fileManagement.getPath()));
        return new ByteArrayResource(data);
    }
}
