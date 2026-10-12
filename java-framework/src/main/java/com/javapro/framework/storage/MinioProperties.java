package com.javapro.framework.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * MinIO 对象存储配置(application.yml 中 minio 前缀)
 */
@Data
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

    /** 是否启用文件服务 */
    private boolean enabled = true;

    /** 服务端地址(容器内部访问用,如 http://minio:9000) */
    private String endpoint = "http://localhost:9000";

    /**
     * 生成预签名 URL 使用的地址(浏览器访问用,如 http://localhost:9000)。
     * S3 签名与 Host 绑定,容器内外地址不同时必须分别指定;留空则使用 endpoint。
     */
    private String presignEndpoint;

    private String accessKey = "javapro";

    private String secretKey = "javapro123456";

    private String bucket = "javapro";

    /** 预签名下载 URL 有效期(小时) */
    private int urlExpireHours = 1;

    public String getPresignEndpointOrDefault() {
        return presignEndpoint == null || presignEndpoint.isBlank() ? endpoint : presignEndpoint;
    }
}
