package net.eson.toilet.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.eson.toilet.component.WechatConfig;
import net.eson.toilet.dto.UserUpdateRequest;
import net.eson.toilet.entity.MiniUser;
import net.eson.toilet.service.MiniUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Eson
 * @date 2025年08月20日 17:03
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private MiniUserService userService;

    private final WechatConfig wechatConfig;

    public UserController(WechatConfig wechatConfig) {
        this.wechatConfig = wechatConfig;
    }

    @PostMapping("/login")
    public MiniUser login(@RequestBody Map<String, String> body) throws JsonProcessingException {
        String code = body.get("code");
        String nickname = body.get("nickname");

        // 调用微信接口换openid
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://api.weixin.qq.com/sns/jscode2session" +
                "?appid=" + wechatConfig.getWX_APPID() +
                "&secret=" + wechatConfig.getWX_SECRET() +
                "&js_code=" + code +
                "&grant_type=authorization_code";

        // 先获取String
        String respStr = restTemplate.getForObject(url, String.class);

        // 用Jackson解析成Map
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> resp = objectMapper.readValue(respStr, Map.class);

        String openid = (String) resp.get("openid");
        if (openid == null) {
            throw new RuntimeException("Invalid code: " + respStr);
        }

        // 登录或创建用户
        return userService.loginOrCreate(openid, nickname);
    }

    @GetMapping("/topUser")
    public List<MiniUser> getLeaderboard() {
        return userService.getTopUsersFromRedis(10); // 从Redis取前10
    }

    @PostMapping("/update")
    public ResponseEntity<?> update(@RequestBody UserUpdateRequest req) {
        // 必须传 openid
        if (req.getOpenid() == null || req.getOpenid().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "openid 必填"));
        }

        // 仅更新：按 openid 查用户，查不到直接返回 404，不新增
        MiniUser user = userService.findByOpenid(req.getOpenid());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "用户不存在"));
        }

        // 覆盖非空字段
        if (req.getNickname() != null) user.setNickname(req.getNickname().trim());
        if (req.getAvatar() != null) user.setAvatarUrl(req.getAvatar().trim());
        // 如需记录最后一次 username/userId 也可顺便更新（非主键）
        if (req.getUsername() != null) user.setUsername(req.getUsername().trim());

        user.setUpdatedAt(LocalDateTime.now());
        userService.updateById(user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "code", 0,
                "data", Map.of(
                        "openid", user.getOpenid(),
                        "username", user.getUsername(),
                        "nickname", user.getNickname(),
                        "avatar", user.getAvatarUrl()
                )
        ));
    }
}
    