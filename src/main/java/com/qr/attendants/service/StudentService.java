package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.Material;
import com.qr.attendants.model.Topic;
import com.qr.attendants.model.User;
import com.qr.attendants.repository.TopicRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class StudentService {
    private final TopicRepository topicRepository;
    private final EntityResolver resolver;

    public StudentService(TopicRepository topicRepository, EntityResolver resolver) {
        this.topicRepository = topicRepository;
        this.resolver = resolver;
    }

    public Map<String, Object> getStudentMaterials(Integer sId) {
        if (sId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "sID is required");
        User student = resolver.requireUser(sId, "Student not found");
        return Map.of("Subjects", resolver.subjectsOf(student));
    }

    public Map<String, Object> getAllTopics(String matRef) {
        if (resolver.isBlank(matRef)) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        Material material = resolver.findMaterial(matRef)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
        List<Map<String, Object>> topics = topicRepository.findByMaterialId(material.getId()).stream()
                .map(resolver::topicView)
                .toList();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "done");
        res.put("Str", topics);
        return res;
    }

    public Map<String, Object> getOneTopic(String topicRef) {
        if (resolver.isBlank(topicRef)) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        Topic t = resolver.findTopic(topicRef)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "done");
        res.put("Str", resolver.topicView(t));
        return res;
    }
}
