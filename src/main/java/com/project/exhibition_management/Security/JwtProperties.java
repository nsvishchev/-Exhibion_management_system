package com.project.exhibition_management.Security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "your-secret-key-change-this-in-production-make-it-very-long-and-secure";
    private long expiration = 86400000; // 24 часа в миллисекундах
    private String issuer = "exhibition-management";
}