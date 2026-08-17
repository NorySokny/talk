package com.chat.talk.controller.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.chat.talk.dto.FileUploadRequest;
import com.chat.talk.dto.MessageRequest;
import com.chat.talk.dto.UploadResponse;
import com.chat.talk.service.CustomUserPrincipal;
import com.chat.talk.service.FileStorageService;
import com.chat.talk.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/media")
public class MediaRestController {

    @Autowired
    private UserService userService;

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping(value = "/profile-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadFile(
            @RequestPart("file") MultipartFile file,
            @RequestPart("data") @Valid MessageRequest request) {

        log.info("Received file upload request: {}", request.getContent());
        log.info("File name: {}, size: {} bytes", file.getOriginalFilename(), file.getSize());

        return ResponseEntity.status(HttpStatus.CREATED).body("TEST");
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadProfile(
            @RequestPart("file") MultipartFile file,
            @RequestPart("data") String jsonData,
            @AuthenticationPrincipal CustomUserPrincipal principal) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            FileUploadRequest request = mapper.readValue(jsonData, FileUploadRequest.class);
            log.info("Received file upload: {}", request.getTitle());

            return ResponseEntity.ok("TEST");

        } catch (JsonProcessingException e) {
            return ResponseEntity.badRequest().body("Invalid JSON data");
        }
    }

    @PostMapping(value = "/upload-profile")
    public ResponseEntity<?> uploadProfile(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "data") @Valid MessageRequest request,
            @AuthenticationPrincipal CustomUserPrincipal user) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(new UploadResponse("File is empty"));
            }

            if (!isImageFile(file.getContentType())) {
                return ResponseEntity.badRequest().body("Only image files are allowed");
            }

            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest().body("File size exceeds 5MB limit");
            }

            String fileName = fileStorageService.storeFile(file);
            userService.updateProfileById(user.getId(), fileName);
            return ResponseEntity
                    .ok(new UploadResponse("File uploaded successfully", fileName, fileName, file.getSize()));
        } catch (Exception e) {
            log.error("Profile upload failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new UploadResponse("Upload failed: " + e.getMessage()));
        }
    }

    private boolean isImageFile(String contentType) {
        return contentType != null &&
                (contentType.equals("image/jpeg") ||
                        contentType.equals("image/png") ||
                        contentType.equals("image/gif"));
    }
}
