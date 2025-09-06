package net.eson.toilet.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.eson.toilet.entity.ToiletReview;
import net.eson.toilet.mapper.ToiletReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Eson
 * @date 2025年08月21日 22:10
 */
@Service
public class ToiletReviewService extends ServiceImpl<ToiletReviewMapper, ToiletReview> {

    @Autowired
    ToiletReviewMapper reviewMapper;


    public List<ToiletReview> findByToiletId(String toiletId) {
        return reviewMapper.selectByToiletId(toiletId);
    }

}
    