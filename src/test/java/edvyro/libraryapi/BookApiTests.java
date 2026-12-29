package edvyro.libraryapi;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Endpoint tests with MockMvc (no real server, no network). @Transactional rolls the database back after each test,
 * so every test starts from the six seeded books. Covers every endpoint and its main errors.
 */
@SpringBootTest
@Transactional
class BookApiTests {
    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void listsTheSixSeededBooks() throws Exception {
        mvc.perform(get("/api/books")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    void searchIgnoresCase() throws Exception {
        mvc.perform(get("/api/books").param("q", "clean")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id").value("B002"));
    }

    @Test
    void unknownBookIs404WithProblemDetails() throws Exception {
        mvc.perform(get("/api/books/B999")).andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value("No book with ID B999"));
    }

    @Test
    void createReturns201AndLocation() throws Exception {
        String body = """
                {"id": "B101", "title": "Monsoon Data Stories", "author": "R. Kulkarni", "category": "Data", "publishedYear": 2021}
                """;
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/books/B101"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void invalidBookIs400WithFieldErrors() throws Exception {
        String body = """
                {"id": "X1", "title": "", "author": "Someone", "category": "Data", "publishedYear": 3000}
                """;
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists()).andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.publishedYear").exists());
    }

    @Test
    void borrowSetsDueDateAndSecondBorrowIs409() throws Exception {
        String due = LocalDate.now(ClockConfig.ZONE).plusDays(14).toString();
        mvc.perform(post("/api/books/B001/borrow").contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": \"M101\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("BORROWED")).andExpect(jsonPath("$.dueDate").value(due));
        mvc.perform(post("/api/books/B001/borrow").contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": \"M102\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void duplicateIdIs409() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("{\"id\": \"B001\", \"title\": \"New Title\", \"author\": \"A. Writer\", \"category\": \"Software\", \"publishedYear\": 2020}")).andExpect(status().isConflict());
    }

    @Test
    void putChangesTitle() throws Exception {
        mvc.perform(put("/api/books/B001").contentType(MediaType.APPLICATION_JSON).content("{\"id\": \"B001\", \"title\": \"New Title\", \"author\": \"A. Writer\", \"category\": \"Software\", \"publishedYear\": 2020}")).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("New Title"));
    }

    @Test
    void putWithDifferentIdIs409() throws Exception {
        mvc.perform(put("/api/books/B001").contentType(MediaType.APPLICATION_JSON).content("{\"id\": \"B002\", \"title\": \"New Title\", \"author\": \"A. Writer\", \"category\": \"Software\", \"publishedYear\": 2020}")).andExpect(status().isConflict());
    }

    @Test
    void deleteAvailableBookThenItIsGone() throws Exception {
        mvc.perform(delete("/api/books/B001")).andExpect(status().isNoContent());
        mvc.perform(get("/api/books/B001")).andExpect(status().isNotFound());
    }

    @Test
    void deleteBorrowedBookIs409() throws Exception {
        mvc.perform(delete("/api/books/B002")).andExpect(status().isConflict());
    }

    @Test
    void returnBorrowedBook() throws Exception {
        mvc.perform(post("/api/books/B002/return")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void returnAvailableBookIs409() throws Exception {
        mvc.perform(post("/api/books/B001/return")).andExpect(status().isConflict());
    }

    @Test
    void badMemberIdIs400() throws Exception {
        mvc.perform(post("/api/books/B001/borrow").contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": \"101\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void brokenJsonIs400() throws Exception {
        mvc.perform(post("/api/books/B001/borrow").contentType(MediaType.APPLICATION_JSON).content("{")).andExpect(status().isBadRequest());
    }
}
