package com.dev.file_service.service;

import com.dev.file_service.dto.response.FileData;
import com.dev.file_service.dto.response.FileResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileService {
    FileResponse uploadFile(MultipartFile file) throws IOException;

    FileData download(String fileName) throws IOException;
}
