package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.Doctor;
import com.qr.attendants.model.Matrial;
import com.qr.attendants.model.Topic;
import com.qr.attendants.repository.DoctorRepository;
import com.qr.attendants.repository.MatrialRepository;
import com.qr.attendants.repository.TopicRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final MatrialRepository matrialRepository;
    private final TopicRepository topicRepository;

    public DoctorService(DoctorRepository doctorRepository, MatrialRepository matrialRepository, TopicRepository topicRepository) {
        this.doctorRepository = doctorRepository;
        this.matrialRepository = matrialRepository;
        this.topicRepository = topicRepository;
    }

    public Map<String, Object> getDoctorMaterials(Integer dId) {
        if (dId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "dID is required");
        Doctor doctor = doctorRepository.findByDoctorId(dId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Doctor not found"));
        List<String> subjects = doctor.getSubjects() == null ? List.of() : doctor.getSubjects();
        return Map.of("Subjects", subjects);
    }

    public Map<String, Object> addTopic(String name, Integer matId) {
        if (isBlank(name)) throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required");
        if (matId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Mat_ID is required");
        Matrial matrial = matrialRepository.findByMaterialId(matId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
        String matRef = matrial.getId(); // mongo _id (matches original)
        topicRepository.findByNameAndMatRef(name.trim(), matRef).ifPresent(t -> { throw new ApiException(HttpStatus.CONFLICT, "Topic already exists for this material"); });

        long count = topicRepository.count() + 1;
        String qr = count + "-" + matrial.getMaterialId();
        Instant now = Instant.now();

        Topic topic = new Topic();
        topic.setTopicId(String.valueOf(count));
        topic.setName(name.trim());
        topic.setQr(qr);
        topic.setMatRef(matRef);
        topic.setCreatedAt(now);
        topic.setUpdatedAt(now);
        Topic savedTopic = topicRepository.save(topic);

        List<String> topics = matrial.getTopics() == null ? new ArrayList<>() : new ArrayList<>(matrial.getTopics());
        topics.add(name.trim());
        matrial.setTopics(topics);
        matrial.setUpdatedAt(now);
        Matrial savedMatrial = matrialRepository.save(matrial);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Topic created");
        res.put("matrial", savedMatrial);
        res.put("savedtopic", savedTopic);
        return res;
    }

    public Map<String, Object> getAllTopics(String matRef) {
        if (isBlank(matRef)) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        // verify material exists by mongo id (backward compat: matRef is material mongo _id)
        matrialRepository.findById(matRef).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
        List<Topic> topics = topicRepository.findByMatRef(matRef);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "done");
        res.put("Str", topics);
        return res;
    }

    public Map<String, Object> getOneTopic(String topicMongoId) {
        if (isBlank(topicMongoId)) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        Topic t = topicRepository.findById(topicMongoId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "done");
        res.put("Str", t);
        return res;
    }

    public Map<String, Object> updateTopic(String topicMongoId, String name) {
        if (isBlank(topicMongoId)) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        if (isBlank(name)) throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required");
        Topic t = topicRepository.findById(topicMongoId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        String oldName = t.getName();
        t.setName(name.trim());
        t.setUpdatedAt(Instant.now());
        Topic saved = topicRepository.save(t);

        if (t.getMatRef() != null && oldName != null && !oldName.equals(name.trim())) {
            matrialRepository.findById(t.getMatRef()).ifPresent(m -> {
                List<String> topics = m.getTopics() == null ? new ArrayList<>() : new ArrayList<>(m.getTopics());
                int idx = topics.indexOf(oldName);
                if (idx >= 0) topics.set(idx, name.trim());
                else topics.add(name.trim());
                m.setTopics(topics);
                m.setUpdatedAt(Instant.now());
                matrialRepository.save(m);
            });
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Topic updated");
        res.put("Str", saved);
        return res;
    }

    public Map<String, Object> removeTopic(String name, String matRef) {
        if (isBlank(name)) throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required");
        if (isBlank(matRef)) throw new ApiException(HttpStatus.BAD_REQUEST, "Mat_ref is required");
        Topic topic = topicRepository.findByNameAndMatRef(name.trim(), matRef)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        topicRepository.delete(topic);

        Matrial matrial = matrialRepository.findById(matRef).orElse(null);
        if (matrial != null) {
            List<String> topics = matrial.getTopics() == null ? new ArrayList<>() : new ArrayList<>(matrial.getTopics());
            topics.remove(name.trim());
            matrial.setTopics(topics);
            matrial.setUpdatedAt(Instant.now());
            matrialRepository.save(matrial);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Topic deleted");
        res.put("deletedTopic", topic);
        if (matrial != null) res.put("matrial", matrial);
        return res;
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
