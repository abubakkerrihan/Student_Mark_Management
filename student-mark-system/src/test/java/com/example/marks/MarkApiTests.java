package com.example.marks;

import com.example.marks.repository.MarkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class MarkApiTests {

    @Autowired MockMvc mvc;
    @Autowired MarkRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    private ResultActions add(String name, String subject, int marks) throws Exception {
        String json = """
                {"studentName":"%s","subject":"%s","marks":%d,"examDate":"2026-11-10"}
                """.formatted(name, subject, marks);
        return mvc.perform(post("/api/v1/marks").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createReadUpdateDelete() throws Exception {
        add("Asha", "Maths", 80).andExpect(status().isCreated()).andExpect(jsonPath("$.studentId").isNumber());
        Integer id = repository.findAll().get(0).getStudentId();

        mvc.perform(get("/api/v1/marks")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/v1/marks/" + id)).andExpect(jsonPath("$.studentName").value("Asha"));
        mvc.perform(put("/api/v1/marks/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"Asha\",\"subject\":\"Maths\",\"marks\":95,\"examDate\":\"2026-11-10\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.marks").value(95));
        mvc.perform(delete("/api/v1/marks/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/marks/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void reports() throws Exception {
        add("A", "Maths", 40);
        add("B", "Science", 90);
        add("C", "maths", 70);

        mvc.perform(get("/api/v1/marks/reports/threshold?minMarks=70")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/v1/marks/reports/subject?subject=MATHS")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/v1/marks/reports/top?limit=2"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].studentName").value("B"))
                .andExpect(jsonPath("$[1].studentName").value("C"));
    }

    @Test
    void validation() throws Exception {
        add("A", "Maths", 101).andExpect(status().isBadRequest());
        add("A", "Maths", -1).andExpect(status().isBadRequest());
        add("A", "   ", 50).andExpect(status().isBadRequest());
        add("A", "Maths", 0).andExpect(status().isCreated());
        add("B", "Maths", 100).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/marks/reports/top?limit=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/marks/reports/threshold")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/marks/reports/subject?subject=")).andExpect(status().isBadRequest());
    }
}
