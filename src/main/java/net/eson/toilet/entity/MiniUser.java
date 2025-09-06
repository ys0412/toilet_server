package net.eson.toilet.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Eson
 * @date 2025年08月20日 17:15
 */
@Data
@TableName("mini_users")
public class MiniUser {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String openid;

    private String username;

    private String nickname;

    private String avatarUrl;

    private Integer points = 0;

    private Byte status = 1;

    private LocalDateTime lastLoginAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}