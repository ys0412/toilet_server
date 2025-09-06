package net.eson.toilet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Eson
 * @date 2025年08月22日 10:32
 */
@Data
@TableName("toilet")
public class Toilet {

    @TableId(type = IdType.AUTO)
    private Long id;  // 系统内部自增ID

    private String poiId;   // 第三方POI唯一ID（腾讯/高德）
    private String name;    // 厕所名称
    private String address; // 地址
    private Double latitude;  // 纬度
    private Double longitude; // 经度
    private Integer totalScore; //总分
    private Double avgScore;   // 平均评分
    private Integer reviewCount; // 总评分数

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
    