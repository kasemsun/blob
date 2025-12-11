package com.example.blobstorage.controller;

import com.example.blobstorage.service.BlobStorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blobs")
public class BlobStorageController {

    private final BlobStorageService blobStorageService;

    public BlobStorageController(BlobStorageService blobStorageService) {
        this.blobStorageService = blobStorageService;
    }

    /**
     * อัพโหลดไฟล์
     * POST /api/blobs/upload
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String url = blobStorageService.uploadFile(file);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "อัพโหลดสำเร็จ");
            response.put("fileName", file.getOriginalFilename());
            response.put("url", url);
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "อัพโหลดไม่สำเร็จ: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * อัพโหลดไฟล์ด้วย custom name
     * POST /api/blobs/upload/{blobName}
     */
    @PostMapping("/upload/{blobName}")
    public ResponseEntity<Map<String, String>> uploadFileWithName(
            @PathVariable String blobName,
            @RequestParam("file") MultipartFile file) {
        try {
            String url = blobStorageService.uploadFile(blobName, file);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "อัพโหลดสำเร็จ");
            response.put("fileName", blobName);
            response.put("url", url);
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "อัพโหลดไม่สำเร็จ: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * อัพโหลดข้อความ
     * POST /api/blobs/text/{blobName}
     */
    @PostMapping("/text/{blobName}")
    public ResponseEntity<Map<String, String>> uploadText(
            @PathVariable String blobName,
            @RequestBody String content) {
        try {
            String url = blobStorageService.uploadText(blobName, content);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "อัพโหลดสำเร็จ");
            response.put("fileName", blobName);
            response.put("url", url);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "อัพโหลดไม่สำเร็จ: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ดาวน์โหลดไฟล์
     * GET /api/blobs/download/{blobName}
     */
    @GetMapping("/download/{blobName}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String blobName) {
        try {
            byte[] data = blobStorageService.downloadFile(blobName);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + blobName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * ดาวน์โหลดไฟล์เป็น text
     * GET /api/blobs/text/{blobName}
     */
    @GetMapping("/text/{blobName}")
    public ResponseEntity<String> downloadText(@PathVariable String blobName) {
        try {
            String content = blobStorageService.downloadText(blobName);
            return ResponseEntity.ok(content);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * ลบไฟล์
     * DELETE /api/blobs/{blobName}
     */
    @DeleteMapping("/{blobName}")
    public ResponseEntity<Map<String, String>> deleteFile(@PathVariable String blobName) {
        try {
            blobStorageService.deleteFile(blobName);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "ลบไฟล์สำเร็จ");
            response.put("fileName", blobName);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "ลบไฟล์ไม่สำเร็จ: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * แสดงรายการไฟล์ทั้งหมด
     * GET /api/blobs
     */
    @GetMapping
    public ResponseEntity<List<String>> listFiles() {
        try {
            List<String> files = blobStorageService.listFiles();
            return ResponseEntity.ok(files);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * ตรวจสอบว่าไฟล์มีอยู่หรือไม่
     * GET /api/blobs/exists/{blobName}
     */
    @GetMapping("/exists/{blobName}")
    public ResponseEntity<Map<String, Boolean>> fileExists(@PathVariable String blobName) {
        boolean exists = blobStorageService.fileExists(blobName);
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        
        return ResponseEntity.ok(response);
    }

    /**
     * ดึง URL ของไฟล์
     * GET /api/blobs/url/{blobName}
     */
    @GetMapping("/url/{blobName}")
    public ResponseEntity<Map<String, String>> getFileUrl(@PathVariable String blobName) {
        try {
            String url = blobStorageService.getFileUrl(blobName);
            
            Map<String, String> response = new HashMap<>();
            response.put("url", url);
            response.put("fileName", blobName);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}