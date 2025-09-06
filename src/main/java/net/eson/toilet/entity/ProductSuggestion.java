package net.eson.toilet.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 建议表
 * @author Eson
 * @date 2025年08月21日 10:28
 */

@Data
public class ProductSuggestion {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String type;

    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
    