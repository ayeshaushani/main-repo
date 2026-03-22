package lk.ijse.eca.productservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
@Slf4j
public class StorageService {

    @Value("${spring.cloud.gcp.storage.bucket-name:eca-product-images}")
    private String bucketName;

    @Value("${storage.local-mode:true}")
    private boolean localMode;

    public String uploadFile(MultipartFile file) throws IOException {
        if (localMode) {
            log.info("Local mode - skipping GCS upload for: {}", file.getOriginalFilename());
            return "http://localhost:8082/images/" + file.getOriginalFilename();
        }

        try {
            com.google.cloud.storage.Storage storage =
                com.google.cloud.storage.StorageOptions.getDefaultInstance().getService();

            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            com.google.cloud.storage.BlobId blobId = com.google.cloud.storage.BlobId.of(bucketName, filename);
            com.google.cloud.storage.BlobInfo blobInfo = com.google.cloud.storage.BlobInfo.newBuilder(blobId)
                    .setContentType(file.getContentType())
                    .build();
            storage.create(blobInfo, file.getBytes());
            String publicUrl = String.format("https://storage.googleapis.com/%s/%s", bucketName, filename);
            log.info("Uploaded file to GCS: {}", publicUrl);
            return publicUrl;
        } catch (Exception e) {
            log.warn("GCS upload failed, returning placeholder: {}", e.getMessage());
            return "http://localhost:8082/images/" + file.getOriginalFilename();
        }
    }

    public void deleteFile(String filename) {
        if (localMode) {
            log.info("Local mode - skipping GCS delete for: {}", filename);
            return;
        }
        try {
            com.google.cloud.storage.Storage storage =
                com.google.cloud.storage.StorageOptions.getDefaultInstance().getService();
            com.google.cloud.storage.BlobId blobId = com.google.cloud.storage.BlobId.of(bucketName, filename);
            storage.delete(blobId);
            log.info("Deleted file from GCS: {}", filename);
        } catch (Exception e) {
            log.warn("GCS delete failed: {}", e.getMessage());
        }
    }
}