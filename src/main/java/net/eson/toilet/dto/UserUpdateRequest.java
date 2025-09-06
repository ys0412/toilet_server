package net.eson.toilet.dto;

import lombok.Data;

/**
 * @author Eson
 * @date 2025年08月21日 15:34
 */
@Data
public class UserUpdateRequest {
    private String openid;   // 必填
    private String username; // 可选（记录最近一次）
    private String userId;   // 可选（外部ID）
    private String nickname; // 可选
    private String avatar;   // 可选
}
    