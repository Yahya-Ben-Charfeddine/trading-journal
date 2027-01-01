package com.danzo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TradeTests extends ApiTestBase {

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

    @Test
    void editWithEntryBelowStopReturns400() throws Exception {
        String myTrade = createTrade();

        send(HttpMethod.PUT, myTrade, tokenA, trade("LONG", 90, 98, null))
                .andExpect(status().isBadRequest());
    }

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
}
