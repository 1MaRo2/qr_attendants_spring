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
public class DoctorService {
    private final TopicRepository topicRepository;
    private final EntityResolver resolver;

    public DoctorService(TopicRepository topicRepository, EntityResolver resolver) {
        this.topicRepository = topicRepository;
        this.resolver = resolver;
    }

    public Map<String, Object> getDoctorMaterials(Integer dId) {
        if (dId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "dID is required");
        User doctor = resolver.requireUser(dId, "Doctor not found");
        return Map.of("Subjects", resolver.subjectsOf(doctor));
    }

    public Map<String, Object> addTopic(String name, Integer matId) {
        if (resolver.isBlank(name)) throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required");
        if (matId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Mat_ID is required");
        Material material = resolver.findMaterialByLegacyCode(matId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
        String trimmedName = name.trim();
        if (topicRepository.findByNameAndMaterialId(trimmedName, material.getId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Topic already exists for this material");
        }

        long count = topicRepository.count() + 1;
        Topic topic = new Topic();
        topic.setTopicCode(String.valueOf(count));
        topic.setName(trimmedName);
        topic.setQr(count + "-" + material.getMaterialCode());
        topic.setMaterial(material);
        Topic savedTopic = topicRepository.save(topic);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Topic created");
        res.put("matrial", resolver.materialView(material));
        res.put("savedtopic", resolver.topicView(savedTopic));
        return res;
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

    public Map<String, Object> updateTopic(String topicRef, String name) {
        if (resolver.isBlank(topicRef)) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        if (resolver.isBlank(name)) throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required");
        Topic t = resolver.findTopic(topicRef)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        String trimmedName = name.trim();
        if (!trimmedName.equals(t.getName())) {
            topicRepository.findByNameAndMaterialId(trimmedName, t.getMaterial().getId())
                    .ifPresent(existing -> { throw new ApiException(HttpStatus.CONFLICT, "Topic already exists for this material"); });
            t.setName(trimmedName);
            Topic saved = topicRepository.save(t);
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("message", "Topic updated");
            res.put("Str", resolver.topicView(saved));
            return res;
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Topic updated");
        res.put("Str", resolver.topicView(t));
        return res;
    }

    public Map<String, Object> removeTopic(String name, String matRef) {
        if (resolver.isBlank(name)) throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required");
        if (resolver.isBlank(matRef)) throw new ApiException(HttpStatus.BAD_REQUEST, "Mat_ref is required");
        Material material = resolver.findMaterial(matRef)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
        Topic topic = topicRepository.findByNameAndMaterialId(name.trim(), material.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        Map<String, Object> deleted = resolver.topicView(topic);
        topicRepository.delete(topic);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Topic deleted");
        res.put("deletedTopic", deleted);
        res.put("matrial", resolver.materialView(material));
        return res;
    }
}
