package com.huynhne.department.backend.service;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.huynhne.department.backend.config.AppProperties;
import com.huynhne.department.backend.exception.AppException;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;
    private final AppProperties properties;

    public CloudinaryService(Cloudinary cloudinary, AppProperties properties) {
        this.cloudinary = cloudinary;
        this.properties = properties;
    }

    public UploadResult upload(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (!StringUtils.hasText(properties.getCloudinary().getUrl())
            || properties.getCloudinary().getUrl().contains("<your_api_key>")) {
            throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, "Cloudinary chưa được cấu hình môi trường thật");
        }
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("folder", folder, "resource_type", "image")
            );
            return new UploadResult((String) result.get("public_id"), (String) result.get("secure_url"));
        } catch (IOException exception) {
            throw new AppException(HttpStatus.BAD_GATEWAY, "Không thể tải ảnh lên Cloudinary");
        }
    }

    public record UploadResult(String publicId, String secureUrl) {
    }
}
