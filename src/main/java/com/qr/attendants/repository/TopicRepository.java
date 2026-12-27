package com.qr.attendants.repository;

import com.qr.attendants.model.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findByMaterialId(Long materialId);
    Optional<Topic> findByNameAndMaterialId(String name, Long materialId);
    Optional<Topic> findByTopicCode(String topicCode);
    Optional<Topic> findByQr(String qr);
}
