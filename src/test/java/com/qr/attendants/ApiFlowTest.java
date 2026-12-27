package com.qr.attendants;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qr.attendants.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiFlowTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private UserRepository userRepository;

    private JsonNode postJson(String path, String json, String token) throws Exception {
        var builder = post(path).contentType(MediaType.APPLICATION_JSON).content(json);
        if (token != null) builder.header("Authorization", "Bearer " + token);
        String body = mvc.perform(builder).andExpect(status().is2xxSuccessful()).andReturn()
                .getResponse().getContentAsString();
        return mapper.readTree(body);
    }

    private JsonNode getJson(String path, String token) throws Exception {
        String body = mvc.perform(get(path).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(body);
    }

    @Test
    void fullApiFlow() throws Exception {
        // Health
        assertEquals("hello", getJson("/app", null).get("status").asText());

        // Bootstrap super admin (unauthenticated only while none exists)
        postJson("/add_S_Admin", "{\"ID\":1,\"Name\":\"Root\",\"Email\":\"root@test.com\",\"Password\":\"pass123\"}", null);

        // Second super admin without token must be rejected
        mvc.perform(post("/add_S_Admin").contentType(MediaType.APPLICATION_JSON)
                .content("{\"ID\":99,\"Name\":\"Other\",\"Email\":\"other@test.com\",\"Password\":\"pass123\"}"))
                .andExpect(status().isUnauthorized());

        String superToken = postJson("/logIn", "{\"Email\":\"root@test.com\",\"Password\":\"pass123\"}", null)
                .get("token").asText();

        // Admin, student, doctor, material
        postJson("/addAdmin", "{\"ID\":2,\"Name\":\"Admin\",\"Email\":\"admin@test.com\",\"Password\":\"pass123\"}", superToken);
        postJson("/addStudent", "{\"ID\":10,\"Name\":\"Stu\",\"Email\":\"stu@test.com\",\"Level\":1,\"Password\":\"pass123\"}", superToken);
        postJson("/addDoctor", "{\"ID\":20,\"Name\":\"Doc\",\"Email\":\"doc@test.com\",\"Password\":\"pass123\"}", superToken);
        JsonNode createdMat = postJson("/addMatrial", "{\"ID\":100,\"Name\":\"Math\",\"Code\":\"MTH\",\"Level\":1}", superToken);
        String matDbId = createdMat.get("matrial").get("_id").asText();

        // Assign material
        postJson("/addMatrialtoOneStud", "{\"mID\":100,\"sID\":10}", superToken);
        postJson("/addMatrialtoDoc", "{\"mID\":100,\"dID\":20}", superToken);
        assertEquals("100", getJson("/getStmat?sID=10", superToken).get("Subjects").get(0).asText());
        assertEquals("100", getJson("/getDrmat?dID=20", superToken).get("Subjects").get(0).asText());

        // Topic lifecycle
        JsonNode topicRes = postJson("/addtopic", "{\"Name\":\"Lecture 1\",\"Mat_ID\":100}", superToken);
        String topicDbId = topicRes.get("savedtopic").get("_id").asText();
        assertEquals("1-100", topicRes.get("savedtopic").get("QR").asText());
        assertEquals("Lecture 1", getJson("/getStAlltopic?MId=" + matDbId, superToken).get("Str").get(0).get("Name").asText());
        assertEquals("Lecture 1", getJson("/getDronetopic?MId=" + topicDbId, superToken).get("Str").get("Name").asText());
        mvc.perform(put("/updateDronetopic").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + superToken)
                .content("{\"MId\":\"" + topicDbId + "\",\"Name\":\"Lecture 1 updated\"}"))
                .andExpect(status().isOk());
        assertEquals("Lecture 1 updated", getJson("/getStonetopic?MId=" + topicDbId, superToken).get("Str").get("Name").asText());

        // Attendance: student self check-in via QR, duplicate/unassigned guards, admin delete
        String studentInitialToken = postJson("/logIn", "{\"Email\":\"stu@test.com\",\"Password\":\"pass123\"}", null).get("token").asText();
        JsonNode checkIn = postJson("/checkIn", "{\"sID\":10,\"QR\":\"1-100\"}", studentInitialToken);
        assertEquals("Attendance recorded", checkIn.get("message").asText());
        String attendanceId = checkIn.get("attendance").get("_id").asText();
        assertEquals(1, getJson("/getAttendance?sID=10", studentInitialToken).get("Str").size());
        assertEquals(1, getJson("/getAttendance?MId=" + matDbId, superToken).get("Str").size());
        mvc.perform(post("/checkIn").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + studentInitialToken)
                .content("{\"sID\":10,\"QR\":\"1-100\"}"))
                .andExpect(status().isConflict());
        postJson("/addStudent", "{\"ID\":11,\"Name\":\"Other\",\"Email\":\"other@test.com\",\"Level\":1,\"Password\":\"pass123\"}", superToken);
        String otherStudentToken = postJson("/logIn", "{\"Email\":\"other@test.com\",\"Password\":\"pass123\"}", null).get("token").asText();
        mvc.perform(post("/checkIn").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + otherStudentToken)
                .content("{\"sID\":11,\"QR\":\"1-100\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/removeAttendance").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + superToken)
                .content("{\"ID\":\"" + attendanceId + "\"}"))
                .andExpect(status().isOk());
        assertEquals(0, getJson("/getAttendance?MId=" + matDbId, superToken).get("Str").size());

        mvc.perform(delete("/removetopic").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + superToken)
                .content("{\"Name\":\"Lecture 1 updated\",\"Mat_ref\":\"" + matDbId + "\"}"))
                .andExpect(status().isOk());
        assertEquals(0, getJson("/getDrAlltopic?MId=" + matDbId, superToken).get("Str").size());

        // Password change and logout
        mvc.perform(put("/changePassword").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + superToken)
                .content("{\"ID\":10,\"oldPassword\":\"pass123\",\"newPassword\":\"newpass123\",\"cPassword\":\"newpass123\"}"))
                .andExpect(status().isOk());
        String studentToken = postJson("/logIn", "{\"Email\":\"stu@test.com\",\"Password\":\"newpass123\"}", null).get("token").asText();
        postJson("/logout", "{\"ID\":10}", studentToken);
        assertFalse(userRepository.findByUserCode(10).orElseThrow().getLoggedIn());

        // Role enforcement: student cannot create material
        mvc.perform(post("/addMatrial").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + studentToken)
                .content("{\"ID\":101,\"Name\":\"Chem\",\"Code\":\"CHM\",\"Level\":1}"))
                .andExpect(status().isForbidden());
    }
}
