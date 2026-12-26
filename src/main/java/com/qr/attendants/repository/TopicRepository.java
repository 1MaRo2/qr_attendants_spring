package com.qr.attendants.repository;

import com.qr.attendants.model.Topic;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends MongoRepository<Topic, String> {
    List<Topic> findByMatRef(String matRef);
    Optional<Topic> findByNameAndMatRef(String name, String matRef);
}
