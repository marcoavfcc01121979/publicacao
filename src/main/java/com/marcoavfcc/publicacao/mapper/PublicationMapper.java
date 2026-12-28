package com.marcoavfcc.publicacao.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.marcoavfcc.publicacao.controller.request.PublicationRequest;
import com.marcoavfcc.publicacao.domain.Publication;
import com.marcoavfcc.publicacao.repository.entiry.PublicationEntity;

@Mapper(componentModel = "spring")
public interface PublicationMapper {

    @Mapping(target = "id", ignore = true)
    PublicationEntity toPublicationEntity(Publication publication);

    Publication toPublication(PublicationEntity publicationEntity);

    @Mapping(target = "id", ignore = true)
    Publication toPublication(PublicationRequest publicationRequest);

}
