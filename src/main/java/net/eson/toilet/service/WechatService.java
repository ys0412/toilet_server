package net.eson.toilet.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.eson.toilet.util.HttpUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * @author Eson
 * @date 2025年08月22日 16:35
 */
@Service
public class WechatService {

    @Value("${wechat.WX_APPID}")
    private String appid;

    @Value("${wechat.WX_SECRET}")
    private String secret;

    private String accessToken;
    private LocalDateTime expireTime;

    // 获取并缓存 access_token
    public String getAccessToken() throws IOException {
        if (accessToken != null && expireTime != null && expireTime.isAfter(LocalDateTime.now())) {
            return accessToken;
        }

        String url = String.format("https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s", appid, secret);

        String resp = HttpUtil.get(url);
        JsonNode json = new ObjectMapper().readTree(resp);
        accessToken = json.get("access_token").asText();
        int expiresIn = json.get("expires_in").asInt();
        expireTime = LocalDateTime.now().plusSeconds(expiresIn - 200); // 提前200秒刷新
        return accessToken;
    }

}

