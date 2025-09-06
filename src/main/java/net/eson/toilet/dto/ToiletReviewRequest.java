package net.eson.toilet.dto;

import lombok.Data;

/**
 * @author Eson
 * @date 2025年08月21日 22:07
 */
@Data
public class ToiletReviewRequest {
    private String openid;        // 必填，用来找用户
    private String toiletId;        // 卫生间ID
    private String toiletName;
    private Double latitude;
    private Double longitude;
    private Integer overallScore; // 评分
    private String tags;          // 标签 (JSON或逗号分隔字符串)
    private String images;        // 图片 (JSON数组字符串)
    private String comment;       // 评论 (可选)

}
    