package com.fifgroup.demo.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

// Menangani kasus di mana file yang di-upload melebihi batas maksimal
// (spring.servlet.multipart.max-file-size / max-request-size di application.yml).
// Tanpa handler ini, Tomcat/Spring akan menolak koneksi secara "kasar" sebelum
// request sempat sampai ke controller manapun, yang di browser muncul sebagai
// "Failed to fetch" (network error) alih-alih response JSON yang jelas.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        Map<String, String> err = new LinkedHashMap<String, String>();
        err.put("error", "File terlalu besar. Batas maksimal request adalah 50MB.");
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(err);
    }
}
