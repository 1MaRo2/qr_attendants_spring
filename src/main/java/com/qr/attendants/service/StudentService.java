package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.Student;
import com.qr.attendants.model.Topic;
import com.qr.attendants.repository.MatrialRepository;
import com.qr.attendants.repository.StudentRepository;
import com.qr.attendants.repository.TopicRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final TopicRepository topicRepository;
    private final MatrialRepository matrialRepository;

    public StudentService(StudentRepository studentRepository, TopicRepository topicRepository, MatrialRepository matrialRepository) {
        this.studentRepository = studentRepository;
        this.topicRepository = topicRepository;
        this.matrialRepository = matrialRepository;
    }

    public Map<String, Object> getStudentMaterials(Integer sId) {
        if (sId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "sID is required");
        Student student = studentRepository.findByStudentId(sId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student not found"));
        List<String> subjects = student.getSubjects() == null ? List.of() : student.getSubjects();
        return Map.of("Subjects", subjects);
    }

    public Map<String, Object> getAllTopics(String matRef) {
        if (matRef == null || matRef.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        matrialRepository.findById(matRef).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
        List<Topic> topics = topicRepository.findByMatRef(matRef);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "done");
        res.put("Str", topics);
        return res;
    }

    public Map<String, Object> getOneTopic(String topicMongoId) {
        if (topicMongoId == null || topicMongoId.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "MId is required");
        Topic t = topicRepository.findById(topicMongoId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "done");
        res.put("Str", t);
        return res;
    }
}
