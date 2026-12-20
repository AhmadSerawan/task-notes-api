package com.ahmad.task_notes_api;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
class TaskNotesApiApplicationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void shouldCreateCategoryAndTaskThenFetchTasks() throws Exception {
        String categoryName = "Work-" + UUID.randomUUID();

        MvcResult categoryResult = mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + categoryName + "\"}"))
        .andDo(print())
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNumber())
        .andReturn();

Number categoryId = JsonPath.read(
        categoryResult.getResponse().getContentAsString(),
        "$.id"
);

mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Write integration test\", \"categoryId\": " + categoryId + "}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.title").value("Write integration test"))
        .andExpect(jsonPath("$.categoryId").value(categoryId.longValue()));

mockMvc.perform(get("/api/tasks")
                .param("categoryId", String.valueOf(categoryId)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Write integration test"));   }
}