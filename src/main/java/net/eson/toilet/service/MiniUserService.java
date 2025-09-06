package net.eson.toilet.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.PostConstruct;
import net.eson.toilet.entity.MiniUser;
import net.eson.toilet.mapper.MiniUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Eson
 * @date 2025年08月20日 17:20
 */
@Service
public class MiniUserService extends ServiceImpl<MiniUserMapper, MiniUser> {

    @Autowired
    private MiniUserMapper userMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    private static final String LEADERBOARD_KEY = "leaderboard";

    // 生成 6 位 username
    private String genUsername() {
        Random random = new Random();
        int num = random.nextInt(900000) + 100000; // 100000~999999
        return String.valueOf(num);
    }

    public MiniUser loginOrCreate(String openid, String nickname) {
        QueryWrapper<MiniUser> query = new QueryWrapper<>();
        query.eq("openid", openid);
        MiniUser user = userMapper.selectOne(query);

        if (user == null) {
            MiniUser user1 = new MiniUser();
            user1.setOpenid(openid);
            user1.setNickname(nickname);
            // 先插入，让数据库生成 id
            userMapper.insert(user1);

            // 根据 id 算 username
            Long id = user1.getId();
            String username = (id < 1_000_000)
                    ? String.format("%06d", id)
                    : String.valueOf(id);

            // 再直接更新到数据库
            userMapper.update(null,
                    new UpdateWrapper<MiniUser>()
                            .set("username", username)
                            .eq("id", id)
            );
        } else {
            // 已存在 → 更新 nickname/avatarUrl 和 lastLoginAt
            user.setLastLoginAt(java.time.LocalDateTime.now());
            userMapper.updateById(user);
        }

        return userMapper.selectOne(query);
    }

    public List<MiniUser> getTopUsersFromDb(int limit) {
        QueryWrapper<MiniUser> query = new QueryWrapper<>();
        query.eq("status", 1)
                .orderByDesc("points")
                .orderByDesc("last_login_at")
                .last("LIMIT " + limit);
        return this.list(query);
    }

    // 每天更新排行榜
    @Scheduled(cron = "0 0 0 * * ?") // 每天零点更新
    public void updateLeaderboard() {
        List<MiniUser> topUsers = getTopUsersFromDb(10); // 缓存前10名
        redisTemplate.delete(LEADERBOARD_KEY); // 清空旧数据
        for (MiniUser user : topUsers) {
            long lastLoginEpoch = 0;
            if (user.getLastLoginAt() != null) {
                lastLoginEpoch = user.getLastLoginAt().toEpochSecond(ZoneOffset.UTC);
            }
            double score = user.getPoints() + lastLoginEpoch * 1e-6;
            redisTemplate.opsForZSet().add(LEADERBOARD_KEY, user.getId().toString(), score);
        }
        System.out.println("排行榜已更新，前10名已缓存到Redis");
    }

    // 从 Redis 获取排行榜
    public List<MiniUser> getTopUsersFromRedis(int limit) {
        Set<String> userIds = redisTemplate.opsForZSet().reverseRange(LEADERBOARD_KEY, 0, limit - 1);
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 批量查询用户信息
        List<Long> ids = userIds.stream().map(Long::valueOf).collect(Collectors.toList());
        return userMapper.selectBatchIds(ids);
    }

    public MiniUser findByOpenid(String openid) {
        return this.getOne(new QueryWrapper<MiniUser>()
                .eq("openid", openid)
                .last("LIMIT 1")); // 避免多个记录
    }
}
    