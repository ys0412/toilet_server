package net.eson.toilet.component;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Eson
 * @date 2025年04月14日 14:34
 */
@Component
public class MinioInitializer {

    private static final Logger logger = LoggerFactory.getLogger(MinioInitializer.class);
    private final MinioClient minioClient;

    public MinioInitializer(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @Value("${minio.bucket.review-img}")
    private String bucketName;

    @PostConstruct
    public void initMinioBuckets() {
        logger.info("MinIO 初始化完成，使用桶: {}", bucketName);
    }
}
    