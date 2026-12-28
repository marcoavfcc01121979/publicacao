package com.marcoavfcc.publicacao.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.marcoavfcc.publicacao.domain.Comment;

@FeignClient(name = "CommentClient", url = "${client.comments.url}")  
public interface CommentClient {


    @GetMapping("/comments/{publicationId}")
    List<Comment> getComments(@PathVariable String publicationId);
}
