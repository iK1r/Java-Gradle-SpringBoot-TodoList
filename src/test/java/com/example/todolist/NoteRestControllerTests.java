package com.example.todolist;

import com.example.todolist.dto.NoteResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:notes_api_test")
@AutoConfigureMockMvc
@Transactional
class NoteRestControllerTests {

    private static final String URL = "/api/notes";
    private static final String NOTE = """
            {"title":"Spring","content":"Learn REST"}
            """;

    @Autowired
    private MockMvc mvc;

    private String createNote() throws Exception {
        return mvc.perform(post(URL).contentType(APPLICATION_JSON).content(NOTE))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.*", hasSize(3)))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Spring"))
                .andExpect(jsonPath("$.content").value("Learn REST"))
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void fullCrud() throws Exception {
        String path = createNote();

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Learn REST"));

        mvc.perform(put(path).contentType(APPLICATION_JSON).content("""
                {"title":"Updated","content":"Done"}
                """))
                .andExpect(status().isNoContent());

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.content").value("Done"));

        mvc.perform(delete(path)).andExpect(status().isNoContent());
        mvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Note not found: " + path.substring(URL.length() + 1)));
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(NOTE))
                .andExpect(status().isNotFound());
        mvc.perform(delete(path)).andExpect(status().isNotFound());
    }

    @Test
    void listReturnsJsonArray() throws Exception {
        createNote();
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].title", hasItem("Spring")))
                .andExpect(jsonPath("$[*].content", hasItem("Learn REST")));
    }

    @Test
    void rejectInvalidRequestBodies() throws Exception {
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content("""
                {"title":"   ","content":"Hello"}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Title is required"));

        mvc.perform(post(URL).contentType(APPLICATION_JSON).content("""
                {"title":"Spring"}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Content is required"));

        mvc.perform(post(URL).contentType(APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid request body"));
    }

    @Test
    void checkLengthLimits() throws Exception {
        String json = """
                {"title":"%s","content":"%s"}
                """;
        String title = "A".repeat(100);
        String content = "B".repeat(1000);

        mvc.perform(post(URL).contentType(APPLICATION_JSON)
                        .content(json.formatted(title, content)))
                .andExpect(status().isCreated());
        mvc.perform(post(URL).contentType(APPLICATION_JSON)
                        .content(json.formatted(title + "A", content)))
                .andExpect(status().isBadRequest());
        mvc.perform(post(URL).contentType(APPLICATION_JSON)
                        .content(json.formatted(title, content + "B")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidUpdateLeavesNoteUnchanged() throws Exception {
        String path = createNote();
        mvc.perform(put(path).contentType(APPLICATION_JSON).content("""
                {"title":"Changed","content":"   "}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Content is required"));
        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring"))
                .andExpect(jsonPath("$.content").value("Learn REST"));
    }

    @Test
    void rejectInvalidIds() throws Exception {
        String message = "ID must be greater than 0";

        mvc.perform(get(URL + "/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(message));

        mvc.perform(put(URL + "/-1").contentType(APPLICATION_JSON).content(NOTE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(message));

        mvc.perform(delete(URL + "/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(message));

        mvc.perform(get(URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid value for id"));
    }

    @Test
    void htmlFormEditsANoteCreatedByTheApi() throws Exception {
        String path = createNote();
        String id = path.substring(URL.length() + 1);

        mvc.perform(get("/note/list"))
                .andExpect(status().isOk())
                .andExpect(view().name("note/list"))
                .andExpect(content().string(containsString("Learn REST")));

        mvc.perform(get("/note/edit").param("id", id))
                .andExpect(status().isOk())
                .andExpect(model().attribute("note", instanceOf(NoteResponseDto.class)))
                .andExpect(content().string(containsString("Learn REST")));

        mvc.perform(post("/note/edit").param("id", id)
                        .param("title", "Edited in browser")
                        .param("content", "Saved via HTML"))
                .andExpect(redirectedUrl("/note/list"));

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Edited in browser"))
                .andExpect(jsonPath("$.content").value("Saved via HTML"));
    }
}
