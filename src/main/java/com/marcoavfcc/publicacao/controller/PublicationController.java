package com.marcoavfcc.publicacao.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.marcoavfcc.publicacao.controller.request.PublicationRequest;
import com.marcoavfcc.publicacao.domain.Publication;
import com.marcoavfcc.publicacao.mapper.PublicationMapper;
import com.marcoavfcc.publicacao.service.PublicationService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping("/api/v1/publications")
public class PublicationController {


    @Autowired
    private PublicationService publicationService;

    @Autowired
    private PublicationMapper publicationMapper;
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void insert(@Valid @RequestBody PublicationRequest publicationRequest) {
        // Implementation for inserting a publication
        var publication = publicationMapper.toPublication(publicationRequest);
        publicationService.insert(publication);

    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Publication> findAll() {
        // Implementation for retrieving all publications
        return publicationService.findAll();
    }

    @GetMapping("/{id}")
    public Publication findById(@PathVariable("id") String id) {
        // Implementation for retrieving a publication by ID
        return publicationService.findById(id);
    }
    
}
