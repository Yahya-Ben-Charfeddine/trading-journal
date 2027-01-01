package com.danzo.backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TradeTests {

    @Autowired
    private MockMvc mockMvc;

    private String tokenA;
    private String tokenB;
    private String tradesOfA;

    // Runs before every single test, so each test gets two fresh users
    @BeforeEach
    void setUp() throws Exception {
        tokenA = newUser();
        tokenB = newUser();
        tradesOfA = "/api/accounts/" + createAccount(tokenA) + "/trades";
    }

    // ---------- Creating trades ----------

    @Test
    void createTradeReturns201() throws Exception {
        send(HttpMethod.POST, tradesOfA, tokenA, trade("LONG", 100, 98, null))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("AAPL"))
                .andExpect(jsonPath("$.initialStopPrice").value(98))
                .andExpect(jsonPath("$.pnlCents").isEmpty());
    }

    @Test
    void longWithStopAboveEntryReturns400() throws Exception {
        send(HttpMethod.POST, tradesOfA, tokenA, trade("LONG", 100, 102, null))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shortWithStopBelowEntryReturns400() throws Exception{
        send(HttpMethod.POST,tradesOfA,tokenA,trade("SHORT",100,98,null)).andExpect(status().isBadRequest());
    }
    @Test
    void userCanDeleteOwnTrade() throws Exception{
        String myTrade = createTrade();
        send(HttpMethod.DELETE,myTrade,tokenA,null).andExpect(status().isNoContent());
        send(HttpMethod.DELETE,myTrade,tokenA,null).andExpect(status().isNotFound());
    }

    @Test
    void tradesWithoutTokenReturn401() throws Exception {
        send(HttpMethod.GET, tradesOfA, null, null).andExpect(status().isUnauthorized());
    }

    // ---------- Editing trades ----------

    @Test
    void editWithEntryBelowStopReturns400() throws Exception {
        String myTrade = createTrade();

        send(HttpMethod.PUT, myTrade, tokenA, trade("LONG", 90, 98, null))
                .andExpect(status().isBadRequest());
    }

    // ---------- User B tries to reach user A's data ----------

    @Test
    void otherUserCannotListOrAddTrades() throws Exception {
        send(HttpMethod.GET, tradesOfA, tokenB, null).andExpect(status().isNotFound());
        send(HttpMethod.POST, tradesOfA, tokenB, trade("LONG", 100, 98, null)).andExpect(status().isNotFound());
    }

    @Test
    void otherUserCannotEditOrDeleteTrade() throws Exception {
        String tradeOfA = createTrade();

        send(HttpMethod.PUT, tradeOfA, tokenB, trade("LONG", 100, 98, null)).andExpect(status().isNotFound());
        send(HttpMethod.DELETE, tradeOfA, tokenB, null).andExpect(status().isNotFound());

        // A still has the trade
        send(HttpMethod.GET, tradesOfA, tokenA, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void cannotUseSetupOfOtherUser() throws Exception {
        String myTrade = createTrade();
        Long setupOfB = createSetup(tokenB);

        send(HttpMethod.POST, tradesOfA, tokenA, trade("LONG", 100, 98, setupOfB)).andExpect(status().isNotFound());
        send(HttpMethod.PUT, myTrade, tokenA, trade("LONG", 100, 98, setupOfB)).andExpect(status().isNotFound());
    }

    // ---------- Closing trades ----------

    @Test
    void closeTradeCalculatesProfitAndR() throws Exception {
        String myTrade = createTrade();

        send(HttpMethod.POST, myTrade + "/close", tokenA, close(104, "2026-12-21T10:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exitPrice").value(104))
                .andExpect(jsonPath("$.pnlCents").value(19800))
                .andExpect(jsonPath("$.rMultiple").value(1.98));
    }

    @Test
    void closeTradeWithoutStopHasNoR() throws Exception {
        Long id = idOf(send(HttpMethod.POST, tradesOfA, tokenA, trade("LONG", 100, null, null)));

        send(HttpMethod.POST, "/api/trades/" + id + "/close", tokenA, close(104, "2026-12-21T10:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pnlCents").value(19800))
                .andExpect(jsonPath("$.rMultiple").isEmpty());
    }

    @Test
    void closingTwiceReturns409() throws Exception {
        String myTrade = createTrade();
        send(HttpMethod.POST, myTrade + "/close", tokenA, close(104, "2026-12-21T10:00:00Z")).andExpect(status().isOk());

        send(HttpMethod.POST, myTrade + "/close", tokenA, close(90, "2026-12-22T10:00:00Z")).andExpect(status().isConflict());
    }

    @Test
    void closingBeforeOpeningReturns400() throws Exception {
        String myTrade = createTrade();

        send(HttpMethod.POST, myTrade + "/close", tokenA, close(104, "2026-12-19T10:00:00Z")).andExpect(status().isBadRequest());
    }

    @Test
    void otherUserCannotCloseTrade() throws Exception {
        String tradeOfA = createTrade();

        send(HttpMethod.POST, tradeOfA + "/close", tokenB, close(104, "2026-12-21T10:00:00Z")).andExpect(status().isNotFound());
    }

    @Test
    void editingClosedTradeRecalculatesProfitAndR() throws Exception {
        String myTrade = createTrade();
        send(HttpMethod.POST, myTrade + "/close", tokenA, close(104, "2026-12-21T10:00:00Z")).andExpect(status().isOk());

        send(HttpMethod.PUT, myTrade, tokenA, trade("LONG", 102, 98, null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pnlCents").value(9800))
                .andExpect(jsonPath("$.rMultiple").value(0.49));
    }

    @Test
    void editingOpenTradeKeepsProfitEmpty() throws Exception {
        String myTrade = createTrade();

        send(HttpMethod.PUT, myTrade, tokenA, trade("LONG", 102, 98, null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pnlCents").isEmpty());
    }

    @Test
    void openingDateCannotMoveAfterClosingDate() throws Exception {
        String myTrade = createTrade();
        send(HttpMethod.POST, myTrade + "/close", tokenA, close(104, "2026-12-21T10:00:00Z")).andExpect(status().isOk());

        String laterOpening = trade("LONG", 100, 98, null).replace("2026-12-20", "2026-12-22");
        send(HttpMethod.PUT, myTrade, tokenA, laterOpening).andExpect(status().isBadRequest());
    }

    // ---------- Helpers ----------

    // Registers a new user and returns the login token
    private String newUser() throws Exception {
        String user = """
                {"email": "%s@mail.com", "password": "supersecret123"}
                """.formatted(UUID.randomUUID());
        send(HttpMethod.POST, "/api/auth/register", null, user).andExpect(status().isCreated());
        return JsonPath.read(body(send(HttpMethod.POST, "/api/auth/login", null, user)), "$.token");
    }

    private Long createAccount(String token) throws Exception {
        return idOf(send(HttpMethod.POST, "/api/accounts", token, """
                {"name": "Main account", "currency": "EUR", "startingBalanceCents": 1000000, "maxRiskPct": 1.00}
                """));
    }

    private Long createSetup(String token) throws Exception {
        return idOf(send(HttpMethod.POST, "/api/setups", token, """
                {"name": "breakout"}
                """));
    }

    // Creates a valid trade for user A and returns its address, like /api/trades/5
    private String createTrade() throws Exception {
        return "/api/trades/" + idOf(send(HttpMethod.POST, tradesOfA, tokenA, trade("LONG", 100, 98, null)));
    }

    private String trade(String direction, int entry, Integer stop, Long setupId) {
        return """
                {"symbol": " aapl ", "direction": "%s", "quantity": 50, "entryPrice": %d, "initialStopPrice": %d,
                 "setupId": %s, "feesCents": 200, "openedAt": "2026-12-20T10:00:00Z"}
                """.formatted(direction, entry, stop, setupId);
    }

    private String close(int exitPrice, String closedAt) {
        return """
                {"exitPrice": %d, "closedAt": "%s"}
                """.formatted(exitPrice, closedAt);
    }

    private Long idOf(ResultActions result) throws Exception {
        result.andExpect(status().isCreated());
        Number id = JsonPath.read(body(result), "$.id");
        return id.longValue();
    }

    private String body(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString();
    }

    private ResultActions send(HttpMethod method, String path, String token, String json) throws Exception {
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
