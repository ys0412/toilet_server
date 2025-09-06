package net.eson.test;

import io.minio.MinioClient;
import io.minio.errors.MinioException;
import io.minio.messages.Bucket;

import java.util.List;

/**
 * @author Eson
 * @date 2025年08月25日 10:27
 */

public class MinioTest {
    public static void main(String[] args) {
        try {
            MinioClient minioClient =
                    MinioClient.builder()
                            .endpoint("http://47.102.20.194:9000") // 你的 MinIO 地址
                            .credentials("eson_admin", "eson_123456") // 替换成你自己的 key/secret
                            .build();

            // 列出所有 bucket
            List<Bucket> buckets = minioClient.listBuckets();
            for (Bucket bucket : buckets) {
                System.out.println("✅ 找到 bucket: " + bucket.name());
            }

            System.out.println("✅ 连接成功，账号有权限！");
        } catch (MinioException e) {
            System.err.println("❌ MinIO 错误: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ 其他错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
    