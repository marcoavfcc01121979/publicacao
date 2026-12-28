package com.marcoavfcc.publicacao.repository.entiry;

import java.util.List;

import com.marcoavfcc.publicacao.domain.Comment;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import lombok.Data;

@Data
@Document(collection = "publications")
public class PublicationEntity {

    @MongoId
    private String id;
    private String title;
    private String imageUrl;
    private String text;
    private List<Comment> comments;
}
