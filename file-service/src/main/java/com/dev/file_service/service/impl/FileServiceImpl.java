package com.dev.file_service.service.impl;

import com.dev.file_service.dto.FileInfo;
import com.dev.file_service.dto.response.FileData;
import com.dev.file_service.dto.response.FileResponse;
import com.dev.file_service.entity.FileManagement;
import com.dev.file_service.exception.AppException;
import com.dev.file_service.exception.ErrorCode;
import com.dev.file_service.mapper.FileManagementMapper;
import com.dev.file_service.repository.FileManagementRepository;
import com.dev.file_service.repository.FileRepository;
import com.dev.file_service.service.FileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FileServiceImpl implements FileService {
    FileRepository fileRepository;
    FileManagementRepository fileManagementRepository;
    FileManagementMapper fileManagementMapper;

    @Override
    public FileResponse uploadFile(MultipartFile file) throws IOException {
        FileInfo fileInfo = fileRepository.store(file);

        FileManagement fileManagement = fileManagementMapper.toFileManagement(fileInfo);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        fileManagement.setOwnerId(userId);
        fileManagementRepository.save(fileManagement);

        return FileResponse.builder()
                .originalFileName(file.getOriginalFilename())
                .url(fileInfo.getUrl())
                .build();
    }

    @Override
    public FileData download(String fileName) throws IOException {
        FileManagement fileManagement = fileManagementRepository.findById(fileName)
                .orElseThrow(() -> new AppException(ErrorCode.FILE_NOT_FOUND));

        Resource resource = fileRepository.read(fileManagement);

        return new FileData(fileManagement.getContentType(), resource);
    }
}
