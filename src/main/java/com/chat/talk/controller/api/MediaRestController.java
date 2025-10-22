package com.chat.talk.controller.api;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.chat.talk.dto.UploadResponse;
import com.chat.talk.service.CustomUserPrincipal;
import com.chat.talk.service.UserService;


@RestController
@RequestMapping("/api/media")
public class MediaRestController {

    @Value("${upload.path}")
    private String uploadPath;

    @Autowired
    private UserService userService;

    @PostMapping("/upload-profile")
    public ResponseEntity<?> uploadProfile(@RequestParam("file") MultipartFile file, @AuthenticationPrincipal CustomUserPrincipal user) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(new UploadResponse("File is empty"));
            }

            String contentType = file.getContentType();
            // Validate file type
            if (!isImageFile(contentType)) {
                return ResponseEntity.badRequest().body("Only image files are allowed");
            }

            // Validate file size (5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest().body("File size exceeds 5MB limit");
            }

            // Generate unique filename
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
           
             // Save file
            Path filePath = Paths.get(uploadPath, fileName);
            Files.createDirectories(filePath.getParent());
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            userService.updateProfileById(user.getId(), fileName);
            return ResponseEntity.ok(new UploadResponse("File uploaded successfully", fileName, fileName, file.getSize()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new UploadResponse("Upload failed: " + e.getMessage()));
        }
    }
    
    // @PostMapping("/upload/multiple")
    // public ResponseEntity<List<UploadResponse>> uploadMultipleFiles(
    //         @RequestParam("files") MultipartFile[] files) {
        
    //     List<UploadResponse> responses = new ArrayList<>();
        
    //     for (MultipartFile file : files) {
    //         try {
    //             String fileName = saveFile(file);
    //             responses.add(new UploadResponse(
    //                 "Success", 
    //                 fileName, 
    //                 "/api/media/files/" + fileName
    //             ));
    //         } catch (IOException e) {
    //             responses.add(new UploadResponse("Failed: " + e.getMessage()));
    //         }
    //     }
        
    //     return ResponseEntity.ok(responses);
    // }

    private boolean isImageFile(String contentType) {
        return contentType != null && 
           (contentType.equals("image/jpeg") || 
            contentType.equals("image/png") || 
            contentType.equals("image/gif"));
    }

//     @GetMapping("/files/{fileName:.+}")
// public ResponseEntity<Resource> downloadFile(
//         @PathVariable String fileName) {
    
//     try {
//         Path filePath = Paths.get(uploadPath).resolve(fileName);
//         Resource resource = new UrlResource(filePath.toUri());
        
//         if (resource.exists() && resource.isReadable()) {
//             return ResponseEntity.ok()
//                 .contentType(MediaType.APPLICATION_OCTET_STREAM)
//                 .header(HttpHeaders.CONTENT_DISPOSITION, 
//                        "attachment; filename=\"" + resource.getFilename() + "\"")
//                 .body(resource);
//         } else {
//             return ResponseEntity.notFound().build();
//         }
//     } catch (Exception e) {
//         return ResponseEntity.internalServerError().build();
//     }
// }

}
