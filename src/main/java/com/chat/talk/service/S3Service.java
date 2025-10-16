// package com.chat.talk.service;

// import java.util.UUID;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;
// import org.springframework.web.multipart.MultipartFile;

// import io.jsonwebtoken.io.IOException;

// @Service
// public class S3Service {
    
//     @Autowired
//     private AmazonS3 s3Client;
    
//     @Value("${aws.s3.bucket}")
//     private String bucketName;
    
//     public String uploadToS3(MultipartFile file) throws IOException {
//         String fileName = UUID.randomUUID() + "_" + 
//                          file.getOriginalFilename();
        
//         ObjectMetadata metadata = new ObjectMetadata();
//         metadata.setContentType(file.getContentType());
//         metadata.setContentLength(file.getSize());
        
//         s3Client.putObject(new PutObjectRequest(
//             bucketName, 
//             fileName, 
//             file.getInputStream(), 
//             metadata
//         ));
        
//         return s3Client.getUrl(bucketName, fileName).toString();
//     }
// }