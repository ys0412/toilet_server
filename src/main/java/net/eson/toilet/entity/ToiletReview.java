package net.eson.toilet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Eson
 * @date 2025年08月21日 22:04
 */
@Data
@TableName("toilet_review")
public class ToiletReview {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String toiletId;

    private Long userId;

    private Integer overallScore; // 1-5

    private String tags; // 存 JSON 或者逗号分隔字符串

    private String images; // 存 JSON，比如 ["url1","url2"]

    private String comment;

    private Integer pointsAwarded;

    private Integer auditStatus; // 0待审核 1通过 2不通过

    private String auditReason;

    private LocalDateTime auditTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}