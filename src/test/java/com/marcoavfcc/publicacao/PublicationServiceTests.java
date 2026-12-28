package com.marcoavfcc.publicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.marcoavfcc.publicacao.domain.Comment;
import com.marcoavfcc.publicacao.domain.Publication;
import com.marcoavfcc.publicacao.mapper.PublicationMapperImpl;
import com.marcoavfcc.publicacao.repository.PublicationRepository;
import com.marcoavfcc.publicacao.repository.entiry.PublicationEntity;
import com.marcoavfcc.publicacao.service.CommentService;
import com.marcoavfcc.publicacao.service.PublicationService;

@SpringJUnitConfig({PublicationService.class, PublicationMapperImpl.class})
class PublicationServiceTests {

    @MockBean
    private PublicationRepository repository;

    @MockBean
    private CommentService commentService;

    @Autowired
    private PublicationService service;

    @Test
    void insertPreservesPublicationFieldsAndLeavesIdForMongo() {
        var publication = new Publication("Título", "foto.jpg", "Texto",
                List.of(new Comment("Ana", "Comentário")));

        service.insert(publication);

        var saved = ArgumentCaptor.forClass(PublicationEntity.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getId()).isNull();
        assertThat(saved.getValue()).usingRecursiveComparison().ignoringFields("id").isEqualTo(publication);
    }
}
