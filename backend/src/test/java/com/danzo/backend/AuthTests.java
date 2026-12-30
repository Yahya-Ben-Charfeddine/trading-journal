package com.danzo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class AuthTests {

    private static final String PASSWORD = "supersecret123";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerReturns201AndLowercaseEmail() throws Exception {
        register("Anna@Mail.com", PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("anna@mail.com"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        register("ben@mail.com", PASSWORD).andExpect(status().isCreated());

        register("ben@mail.com", PASSWORD).andExpect(status().isConflict());
    }

    @Test
    void loginReturnsToken() throws Exception {
        register("clara@mail.com", PASSWORD).andExpect(status().isCreated());

        login("clara@mail.com", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        register("david@mail.com", PASSWORD).andExpect(status().isCreated());

        login("david@mail.com", "wrongpassword").andExpect(status().isUnauthorized());
    }

    @Test
    void meWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    private ResultActions register(String email, String password) throws Exception {
        return send("/api/auth/register", email, password);
    }

    private ResultActions login(String email, String password) throws Exception {
        return send("/api/auth/login", email, password);
    }

    private ResultActions send(String path, String email, String password) throws Exception {
        String json = """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password);
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
