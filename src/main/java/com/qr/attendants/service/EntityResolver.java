package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.*;
import com.qr.attendants.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Shared lookups that bridge the legacy API identifiers to the relational model. */
@Component
public class EntityResolver {
    private final UserRepository userRepository;
    private final MaterialRepository materialRepository;
    private final TopicRepository topicRepository;
    private final StudentMaterialRepository studentMaterialRepository;
    private final DoctorMaterialRepository doctorMaterialRepository;

    public EntityResolver(UserRepository userRepository, MaterialRepository materialRepository,
                          TopicRepository topicRepository, StudentMaterialRepository studentMaterialRepository,
                          DoctorMaterialRepository doctorMaterialRepository) {
        this.userRepository = userRepository;
        this.materialRepository = materialRepository;
        this.topicRepository = topicRepository;
        this.studentMaterialRepository = studentMaterialRepository;
        this.doctorMaterialRepository = doctorMaterialRepository;
    }

    public User requireUser(Integer code, String message) {
        if (code == null) throw new ApiException(HttpStatus.BAD_REQUEST, "ID is required");
        return userRepository.findByUserCode(code)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, message));
    }

    /** Resolves MId / Mat_ref: DB id first, then legacy material code. */
    public Optional<Material> findMaterial(String ref) {
        if (isBlank(ref)) return Optional.empty();
        Long dbId = asLong(ref);
        if (dbId != null) {
            Optional<Material> byId = materialRepository.findById(dbId);
            if (byId.isPresent()) return byId;
        }
        Integer code = asInt(ref);
        return code != null ? materialRepository.findByMaterialCode(code) : Optional.empty();
    }

    /** Resolves Mat_ID (legacy material code first, then DB id). */
    public Optional<Material> findMaterialByLegacyCode(Integer code) {
        if (code == null) return Optional.empty();
        Optional<Material> byCode = materialRepository.findByMaterialCode(code);
        if (byCode.isPresent()) return byCode;
        return materialRepository.findById(code.longValue());
    }

    /** Resolves MId for topics: DB id first, then legacy topic code. */
    public Optional<Topic> findTopic(String ref) {
        if (isBlank(ref)) return Optional.empty();
        Long dbId = asLong(ref);
        if (dbId != null) {
            Optional<Topic> byId = topicRepository.findById(dbId);
            if (byId.isPresent()) return byId;
        }
        return topicRepository.findByTopicCode(ref);
    }

    /** Legacy "Subjects" list: material codes as strings. */
    public List<String> subjectsOf(User user) {
        if (user.getRole() == 3) {
            return doctorMaterialRepository.findByDoctorId(user.getId()).stream()
                    .map(dm -> dm.getMaterial().getMaterialCode())
                    .sorted()
                    .map(String::valueOf)
                    .toList();
        }
        return studentMaterialRepository.findByStudentId(user.getId()).stream()
                .map(sm -> sm.getMaterial().getMaterialCode())
                .sorted()
                .map(String::valueOf)
                .toList();
    }

    /** Legacy doctor "matrials" list: material codes as integers. */
    public List<Integer> matrialsOf(User doctor) {
        return doctorMaterialRepository.findByDoctorId(doctor.getId()).stream()
                .map(dm -> dm.getMaterial().getMaterialCode())
                .sorted()
                .toList();
    }

    /** Legacy "topics" list on a material: topic names. */
    public List<String> topicNamesOf(Material material) {
        List<String> names = new ArrayList<>();
        for (Topic t : topicRepository.findByMaterialId(material.getId())) {
            names.add(t.getName());
        }
        return names;
    }

    /** Legacy "matrial" response shape (with _id as string and topics as names). */
    public Map<String, Object> materialView(Material m) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("_id", String.valueOf(m.getId()));
        view.put("ID", m.getMaterialCode());
        view.put("Name", m.getName());
        view.put("Code", m.getCode());
        view.put("Level", m.getLevel());
        view.put("topics", topicNamesOf(m));
        view.put("createdAt", m.getCreatedAt());
        view.put("updatedAt", m.getUpdatedAt());
        return view;
    }

    /** Legacy "topic" response shape (Mat_ref = database id of the material). */
    public Map<String, Object> topicView(Topic t) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("_id", String.valueOf(t.getId()));
        view.put("ID", t.getTopicCode());
        view.put("Name", t.getName());
        view.put("QR", t.getQr());
        view.put("Mat_ref", t.getMatRef());
        view.put("createdAt", t.getCreatedAt());
        view.put("updatedAt", t.getUpdatedAt());
        return view;
    }

    public boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    public Long asLong(String s) {
        if (isBlank(s)) return null;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    public Integer asInt(String s) {
        if (isBlank(s)) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }
}
