package com.marcoavfcc.publicacao.service;

import java.util.List;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.marcoavfcc.publicacao.domain.Comment;

@Service
public class RedisService {

    private static final String COMMENT_KEY_PREFIX = "comments:";

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void save(List<Comment> comments, String id){
        redisTemplate.opsForHash().put(COMMENT_KEY_PREFIX, id, comments);
    }

    public List<Comment> findById(String id){
        return (List<Comment>) redisTemplate.opsForHash().get(COMMENT_KEY_PREFIX, id);
    }
}
