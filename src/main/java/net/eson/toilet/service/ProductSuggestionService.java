package net.eson.toilet.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.eson.toilet.entity.ProductSuggestion;
import net.eson.toilet.mapper.ProductSuggestionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Eson
 * @date 2025年08月21日 10:39
 */
@Service
public class ProductSuggestionService extends ServiceImpl<ProductSuggestionMapper,ProductSuggestion> {

    @Autowired
    private ProductSuggestionMapper mapper;

    public void saveSuggestion(Long userId, String type, String content) {
        ProductSuggestion suggestion = new ProductSuggestion();
        suggestion.setUserId(userId);
        suggestion.setType(type);
        suggestion.setContent(content);
        mapper.insert(suggestion);
    }
}
    