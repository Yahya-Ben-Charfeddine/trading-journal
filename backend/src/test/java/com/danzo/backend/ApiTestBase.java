package com.danzo.backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
abstract class ApiTestBase {

    @Autowired
    MockMvc mockMvc;

    String tokenA;
    String tokenB;
    String accountOfA;
    String tradesOfA;

    @BeforeEach
    void setUp() throws Exception {
        tokenA = newUser();
        tokenB = newUser();
        accountOfA = "/api/accounts/" + createAccount(tokenA);
        tradesOfA = accountOfA + "/trades";
    }

    String newUser() throws Exception {
        String user = """
                {"email": "%s@mail.com", "password": "supersecret123"}
                """.formatted(UUID.randomUUID());
        send(HttpMethod.POST, "/api/auth/register", null, user).andExpect(status().isCreated());
        return JsonPath.read(body(send(HttpMethod.POST, "/api/auth/login", null, user)), "$.token");
    }

    Long createAccount(String token) throws Exception {
        return idOf(send(HttpMethod.POST, "/api/accounts", token, """
                {"name": "Main account", "currency": "EUR", "startingBalanceCents": 1000000, "maxRiskPct": 1.00}
                """));
    }

    Long createSetup(String token) throws Exception {
        return idOf(send(HttpMethod.POST, "/api/setups", token, """
                {"name": "breakout"}
                """));
    }

    String createTrade() throws Exception {
        return "/api/trades/" + idOf(send(HttpMethod.POST, tradesOfA, tokenA, trade("LONG", 100, 98, null)));
    }

    String trade(String direction, int entry, Integer stop, Long setupId) {
        return """
                {"symbol": " aapl ", "direction": "%s", "quantity": 50, "entryPrice": %d, "initialStopPrice": %d,
                 "setupId": %s, "feesCents": 200, "openedAt": "2026-12-20T10:00:00Z"}
                """.formatted(direction, entry, stop, setupId);
    }

    String close(int exitPrice, String closedAt) {
        return """
                {"exitPrice": %d, "closedAt": "%s"}
                """.formatted(exitPrice, closedAt);
    }

    Long idOf(ResultActions result) throws Exception {
        result.andExpect(status().isCreated());
        Number id = JsonPath.read(body(result), "$.id");
        return id.longValue();
    }

    String body(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString();
    }

    ResultActions send(HttpMethod method, String path, String token, String json) throws Exception {
        MockHttpServletRequestBuilder request = request(method, path);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mockMvc.perform(request);
    }
}
