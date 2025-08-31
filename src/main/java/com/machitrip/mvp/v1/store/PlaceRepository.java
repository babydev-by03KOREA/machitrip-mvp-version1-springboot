package com.machitrip.mvp.v1.store;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlaceRepository extends MongoRepository<PlaceDoc, String> {
    Page<PlaceDoc> findAllBy(Pageable pageable);
}