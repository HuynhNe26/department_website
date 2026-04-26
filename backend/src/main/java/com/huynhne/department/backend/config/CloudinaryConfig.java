package com.huynhne.department.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cloudinary.Cloudinary;

@Configuration
public class CloudinaryConfig {

    @Bean
    Cloudinary cloudinary(AppProperties properties) {
        return new Cloudinary(properties.getCloudinary().getUrl());
    }
}
