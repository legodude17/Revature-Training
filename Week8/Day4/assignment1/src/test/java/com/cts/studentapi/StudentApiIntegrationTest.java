package com.cts.studentapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
// A fresh application context gives every test an empty in-memory store.
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class StudentApiIntegrationTest {

    private static final String EXISTING_EMAIL = "existing@example.com";
    private static final String NEW_EMAIL = "new@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private long existingId;

    @BeforeEach
    void addExistingStudent() throws Exception {
        existingId = createStudent("Existing Student", 30, EXISTING_EMAIL);
    }

    // RULE-001: name

    @ParameterizedTest(name = "RULE-001: name of {0} characters is accepted")
    @ValueSource(ints = { 3, 30 })
    void acceptsNameAtLimits(int length) throws Exception {
        String name = "a".repeat(length);

        addStudent(name, 25, NEW_EMAIL)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name));
    }

    @ParameterizedTest(name = "RULE-001 / RULE-007: name of {0} characters is rejected")
    @ValueSource(ints = { 2, 31 })
    void rejectsNameOutsideLimits(int length) throws Exception {
        assertRejected(postStudent("a".repeat(length), 25, NEW_EMAIL), 400);
    }

    @ParameterizedTest(name = "RULE-001 / RULE-007: mandatory name rejects [{0}]")
    @NullAndEmptySource
    void rejectsNullOrEmptyName(String name) throws Exception {
        assertRejected(postStudent(name, 25, NEW_EMAIL), 400);
    }

    @Test
    @DisplayName("RULE-001 / RULE-007: omitted name is rejected")
    void rejectsOmittedName() throws Exception {
        assertRejected(postJson("{\"age\":25,\"email\":\"new@example.com\"}"), 400);
    }

    // RULE-002: age

    @ParameterizedTest(name = "RULE-002: age {0} is accepted")
    @ValueSource(ints = { 18, 60 })
    void acceptsAgeAtLimits(int age) throws Exception {
        addStudent("New Student", age, NEW_EMAIL)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.age").value(age));
    }

    @ParameterizedTest(name = "RULE-002 / RULE-007: age {0} is rejected")
    @ValueSource(doubles = { 17, 61, 17.9, 60.5 })
    void rejectsAgeOutsideLimits(double age) throws Exception {
        Number value = age == Math.floor(age) ? (Number) (int) age : (Number) age;

        assertRejected(postStudent("New Student", value, NEW_EMAIL), 400);
    }

    // RULE-003: email

    @Test
    @DisplayName("RULE-003: valid email address is accepted")
    void acceptsValidEmail() throws Exception {
        addStudent("New Student", 25, "first.last@example.co.uk")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("first.last@example.co.uk"));
    }

    @ParameterizedTest(name = "RULE-003 / RULE-007: email [{0}] is rejected")
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "plainaddress", "user@", "@example.com",
            "user@@example.com", "user name@example.com" })
    void rejectsMissingOrInvalidEmail(String email) throws Exception {
        assertRejected(postStudent("New Student", 25, email), 400);
    }

    @Test
    @DisplayName("RULE-003 / RULE-007: omitted email is rejected")
    void rejectsOmittedEmail() throws Exception {
        assertRejected(postJson("{\"name\":\"New Student\",\"age\":25}"), 400);
    }

    // RULE-004: duplicate email

    @ParameterizedTest(name = "RULE-004 / RULE-007: duplicate email [{0}] is rejected")
    @ValueSource(strings = { EXISTING_EMAIL, "EXISTING@EXAMPLE.COM", "Existing@Example.com" })
    void rejectsDuplicateEmail(String email) throws Exception {
        assertRejected(postStudent("New Student", 25, email), 409);
    }

    @Test
    @DisplayName("RULE-004: a different email address is accepted")
    void acceptsDifferentEmail() throws Exception {
        addStudent("New Student", 25, "existing2@example.com")
                .andExpect(status().isCreated());
    }

    // RULE-005: generated unique ID

    @Test
    @DisplayName("RULE-005: each new student gets its own generated ID")
    void generatesUniqueIds() throws Exception {
        long secondId = createStudent("Second Student", 25, "second@example.com");
        long thirdId = createStudent("Third Student", 25, "third@example.com");

        assertNotEquals(existingId, secondId);
        assertNotEquals(existingId, thirdId);
        assertNotEquals(secondId, thirdId);
    }

    @Test
    @DisplayName("RULE-005: ID sent by the client cannot duplicate an existing ID")
    void ignoresDuplicateClientId() throws Exception {
        String body = jsonMapper.writeValueAsString(Map.of(
                "id", existingId, "name", "New Student", "age", 25, "email", NEW_EMAIL));

        String response = mockMvc.perform(postJson(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertNotEquals(existingId, readId(response));
        mockMvc.perform(get("/students/{id}", existingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EXISTING_EMAIL));
    }

    @Test
    @DisplayName("RULE-005: ID generated after a deletion does not clash with a remaining student")
    void generatesUniqueIdAfterDeletion() throws Exception {
        long remainingId = createStudent("Second Student", 25, "second@example.com");
        mockMvc.perform(delete("/students/{id}", existingId)).andExpect(status().isNoContent());

        long newId = createStudent("Third Student", 25, "third@example.com");

        assertNotEquals(remainingId, newId);
    }

    // RULE-006: unknown ID, plus the success responses on the other side

    @Test
    @DisplayName("RULE-006: GET of an existing ID returns 200 and the student")
    void getsExistingStudent() throws Exception {
        mockMvc.perform(get("/students/{id}", existingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(existingId))
                .andExpect(jsonPath("$.name").value("Existing Student"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.email").value(EXISTING_EMAIL));
    }

    @Test
    @DisplayName("RULE-006: DELETE of an existing ID returns 204, then GET and DELETE return 404")
    void deletesExistingStudent() throws Exception {
        mockMvc.perform(delete("/students/{id}", existingId)).andExpect(status().isNoContent());

        mockMvc.perform(get("/students/{id}", existingId)).andExpect(status().isNotFound());
        assertRejected(delete("/students/{id}", existingId), 404);
    }

    @Test
    @DisplayName("RULE-006 / RULE-007: GET of an unknown ID returns 404")
    void getUnknownIdReturnsNotFound() throws Exception {
        assertRejected(get("/students/{id}", existingId + 1000), 404);
    }

    @Test
    @DisplayName("RULE-006 / RULE-007: DELETE of an unknown ID returns 404")
    void deleteUnknownIdReturnsNotFound() throws Exception {
        assertRejected(delete("/students/{id}", existingId + 1000), 404);
    }

    // RULE-007: other rejected requests

    @Test
    @DisplayName("RULE-007: malformed JSON is rejected without changing records")
    void rejectsMalformedJson() throws Exception {
        assertRejected(postJson("{\"name\":"), 400);
    }

    @Test
    @DisplayName("RULE-007: non-numeric age is rejected without changing records")
    void rejectsNonNumericAge() throws Exception {
        assertRejected(postStudent("New Student", "abc", NEW_EMAIL), 400);
    }

    @Test
    @DisplayName("RULE-007: DELETE with a non-numeric ID is rejected without changing records")
    void rejectsNonNumericId() throws Exception {
        assertRejected(delete("/students/abc"), 400);
    }

    @Test
    @DisplayName("RULE-007: GET all returns 200 with the existing records")
    void getsAllStudents() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value(EXISTING_EMAIL));
    }

    // Helpers

    private MockHttpServletRequestBuilder postJson(String body) {
        return post("/students").contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private MockHttpServletRequestBuilder postStudent(String name, Object age, String email) {
        Map<String, Object> student = new HashMap<>();
        student.put("name", name);
        student.put("age", age);
        student.put("email", email);
        return postJson(jsonMapper.writeValueAsString(student));
    }

    private ResultActions addStudent(String name, int age, String email) throws Exception {
        return mockMvc.perform(postStudent(name, age, email));
    }

    private long createStudent(String name, int age, String email) throws Exception {
        String response = addStudent(name, age, email)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return readId(response);
    }

    private long readId(String json) {
        Number id = JsonPath.read(json, "$.id");
        return id.longValue();
    }

    private String storedStudents() throws Exception {
        return mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private void assertRejected(MockHttpServletRequestBuilder request, int expectedStatus) throws Exception {
        String before = storedStudents();

        mockMvc.perform(request).andExpect(status().is(expectedStatus));

        assertEquals(before, storedStudents(), "Rejected request changed the stored records");
    }
}
