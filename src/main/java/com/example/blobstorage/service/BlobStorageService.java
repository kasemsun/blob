package com.example.blobstorage.service;

import com.azure.core.util.BinaryData;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobItem;
import com.azure.storage.blob.models.BlobProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class BlobStorageService {

    private final BlobContainerClient containerClient;

    public BlobStorageService(BlobContainerClient containerClient) {
        this.containerClient = containerClient;
    }

    /**
     * อัพโหลดไฟล์ไปยัง Blob Storage
     */
    public String uploadFile(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        BlobClient blobClient = containerClient.getBlobClient(fileName);
        
        blobClient.upload(file.getInputStream(), file.getSize(), true);
        
        return blobClient.getBlobUrl();
    }

    /**
     * อัพโหลดไฟล์ด้วย custom name
     */
    public String uploadFile(String blobName, MultipartFile file) throws IOException {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        
        blobClient.upload(file.getInputStream(), file.getSize(), true);
        
        return blobClient.getBlobUrl();
    }

    /**
     * อัพโหลดข้อมูล String
     */
    public String uploadText(String blobName, String content) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        
        blobClient.upload(BinaryData.fromString(content), true);
        
        return blobClient.getBlobUrl();
    }

    /**
     * ดาวน์โหลดไฟล์
     */
    public byte[] downloadFile(String blobName) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        blobClient.downloadStream(outputStream);
        
        return outputStream.toByteArray();
    }

    /**
     * ดาวน์โหลดไฟล์เป็น String
     */
    public String downloadText(String blobName) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        
        return blobClient.downloadContent().toString();
    }

    /**
     * ลบไฟล์
     */
    public void deleteFile(String blobName) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        blobClient.delete();
    }

    /**
     * แสดงรายการไฟล์ทั้งหมด
     */
    public List<String> listFiles() {
        List<String> fileNames = new ArrayList<>();
        
        for (BlobItem blobItem : containerClient.listBlobs()) {
            fileNames.add(blobItem.getName());
        }
        
        return fileNames;
    }

    /**
     * ตรวจสอบว่าไฟล์มีอยู่หรือไม่
     */
    public boolean fileExists(String blobName) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        return blobClient.exists();
    }

    /**
     * ดึงข้อมูลของไฟล์
     */
    public BlobProperties getFileProperties(String blobName) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        return blobClient.getProperties();
    }

    /**
     * ดึง URL ของไฟล์
     */
    public String getFileUrl(String blobName) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        return blobClient.getBlobUrl();
    }
}