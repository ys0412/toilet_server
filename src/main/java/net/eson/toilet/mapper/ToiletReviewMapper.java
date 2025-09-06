package net.eson.toilet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.eson.toilet.entity.ToiletReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author Eson
 * @date 2025年08月21日 22:12
 */
@Mapper
public interface ToiletReviewMapper extends BaseMapper<ToiletReview> {

    @Select("SELECT * FROM toilet_review WHERE toilet_id = #{toiletId} ORDER BY created_at DESC")
    List<ToiletReview> selectByToiletId(@Param("toiletId") String toiletId);
}
    