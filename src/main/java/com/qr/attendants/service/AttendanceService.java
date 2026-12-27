package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.*;
import com.qr.attendants.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final StudentMaterialRepository studentMaterialRepository;
    private final TopicRepository topicRepository;
    private final EntityResolver resolver;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             StudentMaterialRepository studentMaterialRepository,
                             TopicRepository topicRepository, EntityResolver resolver) {
        this.attendanceRepository = attendanceRepository;
        this.studentMaterialRepository = studentMaterialRepository;
        this.topicRepository = topicRepository;
        this.resolver = resolver;
    }

    /** Record attendance by scanning a topic's QR code (or by topic MId). */
    public Map<String, Object> checkIn(Integer sId, String qr, String topicRef) {
        if (sId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "sID is required");
        User student = resolver.requireUser(sId, "Student not found");
        if (!Integer.valueOf(4).equals(student.getRole())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "User is not a student");
        }

        Topic topic = resolveTopic(qr, topicRef);
        Material material = topic.getMaterial();
        if (!studentMaterialRepository.existsByStudentIdAndMaterialId(student.getId(), material.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Student is not assigned to this material");
        }
        if (attendanceRepository.existsByStudentIdAndTopicId(student.getId(), topic.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Attendance already recorded for this topic");
        }

        StudentAttendance a = new StudentAttendance();
        a.setStudent(student);
        a.setTopic(topic);
        a.setSubject(material.getName());
        a.setDate(LocalDate.now().toString());
        a.setStudentQrId(String.valueOf(student.getUserCode()));
        StudentAttendance saved = attendanceRepository.save(a);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Attendance recorded");
        res.put("attendance", view(saved));
        return res;
    }

    public Map<String, Object> getAttendance(Integer sId, String topicId, String materialRef) {
        List<StudentAttendance> records;
        if (sId != null) {
            User student = resolver.requireUser(sId, "Student not found");
            records = attendanceRepository.findByStudentId(student.getId());
        } else if (!resolver.isBlank(topicId)) {
            Topic topic = resolver.findTopic(topicId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
            records = attendanceRepository.findByTopicId(topic.getId());
        } else if (!resolver.isBlank(materialRef)) {
            Material material = resolver.findMaterial(materialRef)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Material not found"));
            records = topicRepository.findByMaterialId(material.getId()).stream()
                    .flatMap(t -> attendanceRepository.findByTopicId(t.getId()).stream())
                    .toList();
        } else {
            records = attendanceRepository.findAll();
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "done");
        res.put("Str", records.stream().map(this::view).toList());
        return res;
    }

    public Map<String, Object> removeAttendance(Long attendanceId) {
        if (attendanceId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "ID is required");
        StudentAttendance a = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Attendance not found"));
        Map<String, Object> deleted = view(a);
        attendanceRepository.delete(a);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Attendance deleted");
        res.put("deletedAttendance", deleted);
        return res;
    }

    private Topic resolveTopic(String qr, String topicRef) {
        if (!resolver.isBlank(qr)) {
            return topicRepository.findByQr(qr.trim())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found for QR"));
        }
        if (!resolver.isBlank(topicRef)) {
            return resolver.findTopic(topicRef)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Topic not found"));
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "QR or MId is required");
    }

    private Map<String, Object> view(StudentAttendance a) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("_id", String.valueOf(a.getId()));
        view.put("sID", a.getStudent().getUserCode());
        view.put("StudentName", a.getStudent().getName());
        view.put("topicId", String.valueOf(a.getTopic().getId()));
        view.put("Name", a.getTopic().getName());
        view.put("QR", a.getTopic().getQr());
        view.put("Mat_ref", a.getTopic().getMatRef());
        view.put("subject", a.getSubject());
        view.put("date", a.getDate());
        view.put("studentQrId", a.getStudentQrId());
        view.put("attendedAt", a.getAttendedAt());
        return view;
    }
}
