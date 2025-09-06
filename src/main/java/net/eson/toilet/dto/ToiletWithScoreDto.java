package net.eson.toilet.dto;

import lombok.Data;

/**
 * @author Eson
 * @date 2025年08月22日 11:07
 */
@Data
public class ToiletWithScoreDto {
    private String poiId;
    private String name;
    private Double latitude;
    private Double longitude;
    private Double avgScore;   // 对应 Toilet.avgScore
    private Integer reviewCount;   // 对应 Toilet.reviewCount

    // 带参构造函数
    public ToiletWithScoreDto(String poiId, String name, Double latitude, Double longitude,
                              Double avgScore, Integer reviewCount) {
        this.poiId = poiId;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.avgScore = avgScore;
        this.reviewCount = reviewCount;
    }
}
    