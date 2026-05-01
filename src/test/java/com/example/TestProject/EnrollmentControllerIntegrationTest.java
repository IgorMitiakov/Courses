package com.example.TestProject;

import com.example.TestProject.TestProjectApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TestProjectApplication.class)
@Transactional
class EnrollmentControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    void studentCanEnrollAndUpdateProgress() throws Exception {
        String token = authenticate("student@courses.local", "Password123!");

        mockMvc.perform(post("/api/courses/2/enrollments")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseTitle").value("Angular для клиентской части LMS"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        String enrollmentsResponse = mockMvc.perform(get("/api/enrollments/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].courseTitle", hasItem("Angular для клиентской части LMS")))
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(2)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode enrollments = objectMapper.readTree(enrollmentsResponse);
        Long angularEnrollmentId = null;
        for (JsonNode enrollment : enrollments) {
            if ("Angular для клиентской части LMS".equals(enrollment.get("courseTitle").asText())) {
                angularEnrollmentId = enrollment.get("id").asLong();
                break;
            }
        }

        mockMvc.perform(patch("/api/enrollments/{id}", angularEnrollmentId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "progressPercent": 100
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progressPercent").value(100))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    private String authenticate(String email, String password) throws Exception {
        JsonNode response = objectMapper.readTree(mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());

        return response.get("token").asText();
    }
}
