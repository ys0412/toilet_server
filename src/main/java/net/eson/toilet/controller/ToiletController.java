package net.eson.toilet.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import net.eson.toilet.dto.ToiletReviewRequest;
import net.eson.toilet.dto.ToiletReviewsDto;
import net.eson.toilet.dto.ToiletWithScoreDto;
import net.eson.toilet.entity.MiniUser;
import net.eson.toilet.entity.Toilet;
import net.eson.toilet.entity.ToiletReview;
import net.eson.toilet.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Eson
 * @date 2025年08月21日 22:05
 */
@RestController
@RequestMapping("/toilet")
@RequiredArgsConstructor
public class ToiletController {

    private final ToiletReviewService reviewService;
    private final MiniUserService userService;
    private final ToiletService toiletService;
    private final MinioService minioService;
    private final ContentCheckService contentCheckService;

    /**
     * 提交打分
     */
    @PostMapping(value = "/submitReview", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> submitReviewJson(@RequestBody ToiletReviewRequest req) throws Exception {
        // 1. 参数校验
        if (req.getOpenid() == null || req.getOpenid().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "openid 必填"));
        }
        if (req.getToiletId() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "toiletId 必填"));
        }
        if (req.getOverallScore() == null || req.getOverallScore() < 1 || req.getOverallScore() > 5) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "评分必须在1-5之间"));
        }

        // 1) 基础校验（openid、toiletId、overallScore）
        // 2) 文本审核：不合规直接返回
//        if (StringUtils.hasText(req.getComment())) {
//            if (!contentCheckService.checkText(req.getComment(), req.getOpenid())) {
//                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "评论包含违规内容"));
//            }
//        }


        // 2. 查询用户
        MiniUser user = userService.findByOpenid(req.getOpenid());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "用户不存在"));
        }

        // 3. 创建厕所记录或更新评分
        Toilet toilet = toiletService.addOrUpdateByPoi(req);

        // 4. 构建实体
        ToiletReview review = new ToiletReview();
        review.setToiletId(toilet.getPoiId());
        review.setUserId(user.getId());
        review.setOverallScore(req.getOverallScore());
        review.setTags(req.getTags());      // JSON字符串或逗号分隔
        review.setImages(req.getImages());  // JSON字符串
        review.setComment(req.getComment());
        review.setPointsAwarded(10);        // 默认奖励10积分
        review.setAuditStatus(0);           // 默认待审核
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());

        // 5. 保存评论
        reviewService.save(review);

        // 6. 更新用户积分
        user.setPoints(user.getPoints() + 10);
        user.setUpdatedAt(LocalDateTime.now());
        userService.updateById(user);

        // 7. 返回结果
        return ResponseEntity.ok(Map.of(
                "success", true,
                "code", 0,
                "data", Map.of(
                        "reviewId", review.getId(),
                        "toiletId", review.getToiletId(),
                        "userId", user.getId(),
                        "pointsAwarded", review.getPointsAwarded(),
                        "totalPoints", user.getPoints()
                )
        ));
    }


    @GetMapping("/{toiletId}/reviews")
    public ResponseEntity<?> getReviewsByToilet(@PathVariable String toiletId) {
        List<ToiletReview> reviews = reviewService.findByToiletId(toiletId);

        List<ToiletReviewsDto> dtos = reviews.stream().map(r -> {
            MiniUser user = userService.getById(r.getUserId());

            // 转换 tags/images JSON 字符串为 List
            List<String> tags = new ArrayList<>();
            List<String> images = new ArrayList<>();
            try {
                if (r.getTags() != null && !r.getTags().isBlank()) {
                    tags = new ObjectMapper().readValue(r.getTags(), new TypeReference<List<String>>(){});
                }
                if (r.getImages() != null && !r.getImages().isBlank()) {
                    images = new ObjectMapper().readValue(r.getImages(), new TypeReference<List<String>>(){});
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            ToiletReviewsDto dto = new ToiletReviewsDto();
            dto.setId(r.getId());
            dto.setToiletId(r.getToiletId());
            dto.setUserId(r.getUserId());
            dto.setNickname(user != null ? user.getNickname() : "匿名");
            dto.setAvatarUrl(user != null ? user.getAvatarUrl() : null);
            dto.setOverallScore(r.getOverallScore());
            dto.setTags(tags);
            dto.setImages(images);
            dto.setComment(r.getComment());
            dto.setPointsAwarded(r.getPointsAwarded());
            dto.setAuditStatus(r.getAuditStatus());
            dto.setAuditReason(r.getAuditReason());
            dto.setAuditTime(r.getAuditTime());
            dto.setCreatedAt(r.getCreatedAt());
            dto.setUpdatedAt(r.getUpdatedAt());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "code", 0,
                "data", dtos
        ));
    }

    @PostMapping("/listWithScores")
    public ResponseEntity<List<ToiletWithScoreDto>> getToiletsWithScores(@RequestBody List<String> poiIds) {
        // 批量查询厕所
        List<Toilet> toilets = toiletService.findByPoiIds(poiIds);

        // 转换为 DTO，直接使用 Toilet 表里的 avgScore 和 reviewCount
        List<ToiletWithScoreDto> result = toilets.stream().map(toilet ->
                new ToiletWithScoreDto(
                        toilet.getPoiId(),
                        toilet.getName(),
                        toilet.getLatitude(),
                        toilet.getLongitude(),
                        toilet.getAvgScore() != null ? toilet.getAvgScore() : 0.0,
                        toilet.getReviewCount() != null ? toilet.getReviewCount() : 0
                )
        ).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "/review/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> appendImages(@PathVariable Long id,
                                          @RequestPart("images") List<MultipartFile> images,
                                          @RequestParam(required=false) String openid) throws Exception {
        ToiletReview review = reviewService.getById(id);
        if (review == null) return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("success", false, "message", "评论不存在"));

        List<String> newUrls = new ArrayList<>();
        if (images != null) {
            for (MultipartFile file : images) {
                // 1) 先上传到 MinIO 隔离区（私有桶/临时前缀）
                String tmpUrl = minioService.uploadFile(file); // 返回可回源公网URL或可生成预签名的对象信息
                // 2) 生成预签名URL（2-5分钟有效）→ 走微信异步审核
                String presignedUrl = minioService.presign(tmpUrl, Duration.ofMinutes(5));
                boolean accepted = contentCheckService.checkImage(presignedUrl, openid); // 只代表任务受理成功
                // 3) 记录 traceId→对象 的映射（如需回调精确定位，可在 ContentCheckService 返回 trace_id 后落库）
                // 4) 先把 tmpUrl 放入review（可不暴露给前端），待回调通过后“转正”
                newUrls.add(tmpUrl);
            }
        }

        // 合并到 review.images（仍可保持审中状态，前端已根据 auditStatus 控制展示）
        List<String> all = mergeImagesJson(review.getImages(), newUrls);
        review.setImages(new ObjectMapper().writeValueAsString(all));
        review.setUpdatedAt(LocalDateTime.now());
        reviewService.updateById(review);

        return ResponseEntity.ok(Map.of("success", true, "code", 0, "data", Map.of("uploaded", newUrls.size())));
    }

    private List<String> mergeImagesJson(String oldJson, List<String> add) {
        List<String> result = new ArrayList<>();
        try {
            if (oldJson != null && !oldJson.isBlank()) {
                JsonNode arr = new ObjectMapper().readTree(oldJson);
                if (arr.isArray()) {
                    for (JsonNode n : arr) {
                        if (n.isTextual()) result.add(n.asText());
                    }
                }
            }
        } catch (Exception ignore) {}
        if (add != null) {
            for (String u : add) {
                if (u != null && !u.isBlank()) result.add(u);
            }
        }
        // 去重
        result = result.stream().distinct().toList();
        return result;
    }
}
    