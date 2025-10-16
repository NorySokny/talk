package com.chat.talk.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chat.talk.model.MediaFile;
import com.chat.talk.repository.MediaFileRepository;

import io.jsonwebtoken.io.IOException;

@Service
public class MediaService {
    
    @Autowired
    private MediaFileRepository mediaRepository;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    public MediaFile uploadMedia(MultipartFile file) throws IOException {
        String fileName = fileStorageService.storeFile(file);
        
        MediaFile mediaFile = new MediaFile();
        mediaFile.setFileName(fileName);
        mediaFile.setOriginalFileName(file.getOriginalFilename());
        mediaFile.setContentType(file.getContentType());
        mediaFile.setFileSize(file.getSize());
        mediaFile.setUploadedAt(LocalDateTime.now());
        
        return mediaRepository.save(mediaFile);
    }
}