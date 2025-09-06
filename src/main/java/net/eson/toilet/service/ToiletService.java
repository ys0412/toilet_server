package net.eson.toilet.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.eson.toilet.dto.ToiletReviewRequest;
import net.eson.toilet.entity.Toilet;
import net.eson.toilet.mapper.ToiletMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Eson
 * @date 2025年08月22日 10:38
 */
@Service
public class ToiletService extends ServiceImpl<ToiletMapper, Toilet> {

    @Autowired
    private ToiletMapper toiletMapper;

    public List<Toilet> findByPoiIds(List<String> poiIds) {
        return toiletMapper.selectList(new QueryWrapper<Toilet>().in("poi_id", poiIds));
    }

    @Transactional
    public Toilet addOrUpdateByPoi(ToiletReviewRequest req) {
        // 1. 查询厕所是否存在
        Toilet toilet = toiletMapper.selectOne(
                new QueryWrapper<Toilet>().eq("poi_id", req.getToiletId())
        );

        if (toilet == null) {
            // 2. 不存在则创建
            toilet = new Toilet();
            toilet.setPoiId(req.getToiletId());
            toilet.setLatitude(req.getLatitude());
            toilet.setLongitude(req.getLongitude());
            toilet.setReviewCount(1);
            toilet.setName(req.getToiletName());
            toilet.setAvgScore(((double) req.getOverallScore()));
            toilet.setCreatedAt(LocalDateTime.now());
            toilet.setUpdatedAt(LocalDateTime.now());
            toiletMapper.insert(toilet);
        } else {
            // 3. 已存在则更新评分
            Integer reviewCount = toilet.getReviewCount() != null ? toilet.getReviewCount() : 0;
            Double avgScore = toilet.getAvgScore() != null ? toilet.getAvgScore() : 0.0;

            double newAvg = (avgScore * reviewCount + req.getOverallScore()) / (reviewCount + 1);
            toilet.setReviewCount(reviewCount + 1);
            toilet.setAvgScore(newAvg);
            toilet.setUpdatedAt(LocalDateTime.now());
            toiletMapper.updateById(toilet);
        }
        return toilet;
    }

}
    