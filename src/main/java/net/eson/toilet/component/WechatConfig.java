package net.eson.toilet.component;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Eson
 * @date 2025年08月20日 17:25
 */
@Component
@Data
public class WechatConfig {

    @Value("${wechat.WX_APPID}")
    private String WX_APPID;

    @Value("${wechat.WX_SECRET}")
    private String WX_SECRET;

}
    