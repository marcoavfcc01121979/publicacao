package com.marcoavfcc.publicacao.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.marcoavfcc.publicacao.client.CommentClient;
import com.marcoavfcc.publicacao.domain.Comment;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CommentService {

    private final CommentClient commentClient; 

    private final RedisService redisService;

    public CommentService(CommentClient commentClient, RedisService redisService) {
        this.commentClient = commentClient;
        this.redisService = redisService;
    }

    @CircuitBreaker(name = "comments", fallbackMethod = "getCommentsFallback")
    public List<Comment> getComments(String publicationId) {
        // First, try to fetch comments from Redis
        List<Comment> comments = redisService.findById(publicationId);
        if (comments != null && !comments.isEmpty()) {
            return comments;
        }

        // If not in Redis, fetch from the external API
        comments = commentClient.getComments(publicationId);
        // Save to Redis for future requests
        redisService.save(comments, publicationId);
        return comments;
    }

    private List<Comment> getCommentsFallback(String id, Throwable cause){
        log.error("Error fetching comments with id: {}. Falling back to default behavior. Cause: {}", id, cause.getMessage());
        return redisService.findById(id); // Return an empty list as a fallback
        // Alternatively, you could throw a custom exception or return a default value
        // throw new FallbackException(cause);
    }
}
