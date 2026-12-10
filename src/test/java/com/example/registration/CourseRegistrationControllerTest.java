package com.example.registration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;

@SpringBootTest
@AutoConfigureMockMvc
class CourseRegistrationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void homePageExplainsAvailableApi() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test
    void enrollmentAndWaitlistContract() throws Exception {
        setCompleted("a");
        setCompleted("b");
        setCompleted("c");

        mockMvc.perform(post("/api/course-offerings/CS101/learners/a/enroll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENROLLED"));
        mockMvc.perform(post("/api/course-offerings/CS101/learners/b/enroll"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/course-offerings/CS101/learners/c/enroll"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("WAITLISTED"));

        mockMvc.perform(delete("/api/course-offerings/CS101/learners/a/enroll"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/course-offerings/CS101/learners/a/enroll"))
                .andExpect(status().isAccepted());
    }

    @Test
    void prerequisiteAndRepeatedDropContract() throws Exception {
        mockMvc.perform(post("/api/course-offerings/CS101/learners/x/completed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CourseRegistrationController.CompletedCoursesRequest(Set.of()))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/course-offerings/CS101/learners/x/enroll"))
                .andExpect(status().isUnprocessableEntity());
        mockMvc.perform(delete("/api/course-offerings/CS101/learners/x/enroll"))
                .andExpect(status().isNotFound());
    }

    private void setCompleted(String learnerId) throws Exception {
        mockMvc.perform(post("/api/course-offerings/CS101/learners/{learnerId}/completed", learnerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CourseRegistrationController.CompletedCoursesRequest(Set.of("CS100")))))
                .andExpect(status().isOk());
    }
}
