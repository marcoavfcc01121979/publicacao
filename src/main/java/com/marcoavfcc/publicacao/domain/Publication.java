package com.marcoavfcc.publicacao.domain;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Publication {
    private String id;
    private String title;
    private String imageUrl;
    private String text;
    private List<Comment> comments;

    public Publication(String title, String imageUrl, String text, List<Comment> comments) {
        this(null, title, imageUrl, text, comments);
    }
}
