package net.eson.toilet.controller;

import net.eson.toilet.service.ProductSuggestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author Eson
 * @date 2025年08月21日 10:40
 */

@RestController
@RequestMapping("/suggestion")
public class ProductSuggestionController {

    @Autowired
    private ProductSuggestionService service;

    @PostMapping("/submit")
    public Map<String, Object> submitSuggestion(@RequestBody Map<String, String> body) {
        Long userId = Long.valueOf(body.get("userId")); // 前端传用户ID
        String type = body.get("type");
        String content = body.get("content");

        service.saveSuggestion(userId, type, content);
        return Map.of("success", true, "message", "提交成功");
    }
}
    