package net.eson.toilet.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.eson.toilet.util.HttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * @author Eson
 * @date 2025年08月22日 16:43
 */
@Service
public class ContentCheckService {
    @Autowired
    private WechatService weChatService;

    // 异步检测图片是否违规
    public boolean checkImage(String mediaUrl, String openid) throws IOException {
        String token = weChatService.getAccessToken();
        String url = "https://api.weixin.qq.com/wxa/media_check_async?access_token=" + token;

        ObjectNode body = new ObjectMapper().createObjectNode();
        body.put("media_url", mediaUrl); // 你的 minio 图片 URL
        body.put("media_type", 2);       // 2 表示图片
        body.put("openid", openid);      // 用户 openid

        String resp = HttpUtil.postJson(url, body.toString());
        JsonNode json = new ObjectMapper().readTree(resp);

        int errcode = json.get("errcode").asInt();
        return errcode == 0; // 0 代表请求成功，异步结果会通过回调通知
    }

    public boolean checkText(String content, String openid) throws IOException {
        String token = weChatService.getAccessToken();
        String url = "https://api.weixin.qq.com/wxa/msg_sec_check?access_token=" + token;

        ObjectNode body = new ObjectMapper().createObjectNode();
        body.put("content", content);
        body.put("version", 2);
        body.put("openid", openid);

        String resp = HttpUtil.postJson(url, body.toString());
        JsonNode json = new ObjectMapper().readTree(resp);

        int errcode = json.get("errcode").asInt();
        return errcode == 0; // 0 表示合规
    }
}
    