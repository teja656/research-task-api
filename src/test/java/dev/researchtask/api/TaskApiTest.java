package dev.researchtask.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:tasktest;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TaskApiTest {
    @Autowired MockMvc mvc;
    @Autowired TaskRepository repository;
    @Autowired ObjectMapper json;

    @BeforeEach void clearRecords() { repository.deleteAll(); }

    @Test void createReturnsLocationAndThenReadsStoredTask() throws Exception {
        long id = create("Review proposal", "TODO");
        mvc.perform(get("/api/tasks/{id}", id))
            .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Review proposal"));
    }

    @Test void filtersAndPaginatesInStableOrder() throws Exception {
        create("First draft", "TODO");
        create("Review notes", "DONE");
        var last = create("Latest draft", "TODO");
        mvc.perform(get("/api/tasks").param("status", "TODO").param("size", "1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalItems").value(2))
            .andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.items[0].id").value((int) last));
    }

    @Test void updatesAndDeletesTask() throws Exception {
        long id = create("Draft poster", "TODO");
        mvc.perform(put("/api/tasks/{id}", id).contentType("application/json")
            .content("{\"title\":\"Revise poster\",\"status\":\"DONE\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DONE"));
        mvc.perform(get("/api/tasks/{id}", id)).andExpect(jsonPath("$.title").value("Revise poster"));
        mvc.perform(delete("/api/tasks/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/{id}", id)).andExpect(status().isNotFound());
    }

    @Test void rejectsBlankTitleAndMissingStatus() throws Exception {
        mvc.perform(post("/api/tasks").contentType("application/json").content("{\"title\":\"  \"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.title").exists())
            .andExpect(jsonPath("$.errors.status").exists());
    }

    @Test void rejectsInvalidStatusAndPageSize() throws Exception {
        mvc.perform(get("/api/tasks").param("status", "UNKNOWN")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/tasks").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/tasks").contentType("application/json")
            .content("{\"title\":\"Draft\",\"status\":\"UNKNOWN\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test void missingTaskReturns404ForDeleteAndUpdate() throws Exception {
        mvc.perform(delete("/api/tasks/999999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/tasks/999999").contentType("application/json")
            .content("{\"title\":\"Draft\",\"status\":\"TODO\"}")).andExpect(status().isNotFound());
    }

    private long create(String title, String status) throws Exception {
        var result = mvc.perform(post("/api/tasks").contentType("application/json")
            .content(json.createObjectNode().put("title", title).put("status", status).toString()))
            .andExpect(status().isCreated()).andReturn();
        long id = json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
        assertTrue(result.getResponse().getHeader("Location").endsWith("/api/tasks/" + id));
        return id;
    }
}
