package com.marcoavfcc.publicacao.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.marcoavfcc.publicacao.repository.entiry.PublicationEntity;

@Repository
public interface PublicationRepository extends MongoRepository<PublicationEntity, String> {

}
