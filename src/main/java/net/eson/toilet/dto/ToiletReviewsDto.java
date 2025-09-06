package net.eson.toilet.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Eson
 * @date 2025年08月22日 14:38
 */
@Data
public class ToiletReviewsDto {
    private Long id;
    private String toiletId;
    private Long userId;
    private String nickname;      // 用户昵称
    private String avatarUrl;
    private Integer overallScore;
    private List<String> tags;
    private List<String> images;
    private String comment;
    private Integer pointsAwarded;
    private Integer auditStatus;
    private String auditReason;
    private LocalDateTime auditTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
    