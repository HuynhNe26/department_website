package com.huynhne.department.backend.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Security security = new Security();
    private Cloudinary cloudinary = new Cloudinary();
    private Ai ai = new Ai();

    @Getter
    @Setter
    public static class Security {
        private Jwt jwt = new Jwt();
        private Cors cors = new Cors();
        private Lockout lockout = new Lockout();
    }

    @Getter
    @Setter
    public static class Jwt {
        private String issuer;
        private String accessSecret;
        private String refreshSecret;
        private long accessTokenMinutes;
        private long refreshTokenDays;
        private String accessCookieName;
        private String refreshCookieName;
        private boolean secureCookie;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = List.of();
    }

    @Getter
    @Setter
    public static class Lockout {
        private int maxAttempts;
        private long lockMinutes;
    }

    @Getter
    @Setter
    public static class Cloudinary {
        private String url;
    }

    @Getter
    @Setter
    public static class Ai {
        private String baseUrl;
    }
}
