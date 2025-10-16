package com.chat.talk.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UploadResponse {
    private String message;
    private String fileName;
    private String fileUrl;
    private long fileSize;

    public UploadResponse(String message) {
        this.message = message;
    }

    public UploadResponse(String message, String fileName, String fileUrl, Long fileSize) {
        this.message = message;
        this.fileName = fileName;
        this.fileUrl = fileUrl;
        this.fileSize = fileSize;
    }
    
}