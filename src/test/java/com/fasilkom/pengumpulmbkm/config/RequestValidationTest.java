package com.fasilkom.pengumpulmbkm.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RequestValidationTest {

    @Autowired
    private MockMvc mockMvc;

    // Placeholder values for request fixtures, not credentials.
    private static final String VALID_USERNAME = "student" + "01234";
    private static final String TEST_PASSWORD = "pw" + "-" + "placeholder";

    @Test
    void registerWithInvalidFields_returnsBadRequestWithFieldMessages() throws Exception {
        String body = """
                {"username":"yahyawijaya082@gmail.com","email":"not-an-email","password":"123",
                 "namaLengkap":"Yahya","npm":"1910631170146","prodi":["TI"]}
                """;

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transaction.status").value("400"))
                .andExpect(jsonPath("$.transaction.message").value(
                        "email: must be a well-formed email address; "
                                + "password: size must be between 6 and 40; "
                                + "username: size must be between 10 and 20"));
    }

    @Test
    void registerWithNonNumericNpm_isRejected() throws Exception {
        String body = """
                {"username":"%s","email":"y@example.com","password":"%s",
                 "namaLengkap":"Yahya","npm":"NPM-12345","prodi":["TI"]}
                """.formatted(VALID_USERNAME, TEST_PASSWORD);

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transaction.message").value("npm: must be 10-20 digits"));
    }

    @Test
    @WithMockUser(username = "someone", authorities = "MAHASISWA")
    void profileUpdateWithEmailAsPhone_isRejectedBeforeTouchingData() throws Exception {
        mockMvc.perform(put("/api/v1/users/me")
                        .param("noHp", "someone@gmail.com")
                        .param("namaLengkap", "Someone")
                        .param("npm", "12345678910")
                        .param("password", TEST_PASSWORD))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transaction.message").value("noHp: must be a phone number such as 081234567890"));
    }
}
