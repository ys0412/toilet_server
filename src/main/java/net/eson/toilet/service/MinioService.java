package net.eson.toilet.service;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

/**
 * @author Eson
 * @date 2025年08月22日 15:33
 */
@Service
public class MinioService {

    @Autowired
    private MinioClient minioClient;

    @Value("${minio.bucket.review-img}")
    private String bucketName;

    public String uploadFile(MultipartFile file) throws Exception {
        String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .method(Method.GET)
                        .build()
        );
    }

    public String presign(String tempUrlOrKey, Duration ttl) {
        try {
            String objectKey = extractObjectKey(tempUrlOrKey);
            int expires = (int) Math.max(60, Math.min(ttl.getSeconds(), 7 * 24 * 3600)); // 60s~7天
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectKey)
                            .expiry(expires)
                            .build()
            );
        } catch (Exception e) {
            throw new IllegalStateException("生成预签名URL失败", e);
        }
    }

    private String extractObjectKey(String tempUrlOrKey) {
        // 1) 已经是对象 key
        if (!tempUrlOrKey.startsWith("http")) {
            return normalizeKey(tempUrlOrKey);
        }
        // 2) 完整 URL：从 path 中提取
        // 兼容两种样式：
        //  - path-style:   https://minio.example.com/{bucket}/{key}
        //  - vhost-style:  https://{bucket}.minio.example.com/{key}
        URI uri = URI.create(tempUrlOrKey);
        String path = uri.getPath(); // 形如 /bucket/key 或 /key
        if (path == null || path.isBlank()) return "";

        String p = path.startsWith("/") ? path.substring(1) : path; // 去掉前导 /
        int slash = p.indexOf('/');

        // 如果 path 以 bucketName 开头，则去掉 bucket 段
        if (slash > 0) {
            String maybeBucket = p.substring(0, slash);
            if (maybeBucket.equals(bucketName)) {
                return normalizeKey(p.substring(slash + 1));
            }
        }
        // 否则整个 path 就是 key
        return normalizeKey(p);
    }

    private String normalizeKey(String key) {
        // 去掉多余分隔与前导斜杠
        if (key.startsWith("/")) key = key.substring(1);
        return key.replaceAll("^/+","").replaceAll("//+","/");
    }
}
    