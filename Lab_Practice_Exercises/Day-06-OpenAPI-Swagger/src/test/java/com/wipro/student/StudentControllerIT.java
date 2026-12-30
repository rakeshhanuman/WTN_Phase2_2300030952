package com.wipro.student;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentControllerIT {
    @Autowired MockMvc mvc;

    @Test
    void createsAndListsStudent() throws Exception {
        String body = """
            {"studentName":"Asha","department":"CSE","email":"asha@example.com","marks":80}
            """;
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(body))
           .andExpect(status().isCreated());
        mvc.perform(get("/students"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0].studentName").value("Asha"));
    }

    @Test
    void returns404ForMissingStudent() throws Exception {
        mvc.perform(get("/students/999")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidStudent() throws Exception {
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content("{\"marks\":200}"))
           .andExpect(status().isBadRequest());
    }
}
