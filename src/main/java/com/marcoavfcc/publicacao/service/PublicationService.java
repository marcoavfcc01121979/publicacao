package com.marcoavfcc.publicacao.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.marcoavfcc.publicacao.domain.Publication;
import com.marcoavfcc.publicacao.mapper.PublicationMapper;
import com.marcoavfcc.publicacao.repository.PublicationRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PublicationService {

    private final PublicationRepository publicationRepository;
    private final PublicationMapper publicationMapper;
    private final CommentService commentService;

    public PublicationService(PublicationRepository publicationRepository, PublicationMapper publicationMapper, CommentService commentService) {
        this.publicationRepository = publicationRepository;
        this.publicationMapper = publicationMapper;
        this.commentService = commentService;
    }

    public void insert(Publication publication) {
        var publicationEntity = publicationMapper.toPublicationEntity(publication);
        publicationRepository.save(publicationEntity);
    }

    public List<Publication> findAll() {
        var publicationEntities = publicationRepository.findAll();
        return publicationEntities.stream()
                .map(publicationMapper::toPublication)
                .toList();
    }

    
    public Publication findById(String id) {
        var publicationEntity = publicationRepository.findById(id)
                .orElseThrow(() -> new PublicationNotFoundException("Publication not found with id: " + id));

        var comments = commentService.getComments(id);
        publicationEntity.setComments(comments);
        return publicationMapper.toPublication(publicationEntity);
    }

    
}
