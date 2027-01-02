package com.danzo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StatsTests extends ApiTestBase {

    @Test
    void statsOnlyCountClosedTrades() throws Exception {
        closedTrade(98, 104);
        closedTrade(98, 98);
        closedTrade(null, 104);
        createTrade();

        send(HttpMethod.GET, accountOfA + "/stats", tokenA, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closedTrades").value(3))
                .andExpect(jsonPath("$.tradesWithoutStop").value(1))
                .andExpect(jsonPath("$.totalPnlCents").value(29400))
                .andExpect(jsonPath("$.winRatePct").value(66.67))
                .andExpect(jsonPath("$.expectancyR").value(0.48))
                .andExpect(jsonPath("$.averageWinR").value(1.98))
                .andExpect(jsonPath("$.averageLossR").value(-1.02))
                .andExpect(jsonPath("$.profitFactor").value(3.88));
    }

    @Test
    void newAccountHasEmptyStats() throws Exception {
        send(HttpMethod.GET, accountOfA + "/stats", tokenA, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closedTrades").value(0))
                .andExpect(jsonPath("$.totalPnlCents").value(0))
                .andExpect(jsonPath("$.winRatePct").isEmpty())
                .andExpect(jsonPath("$.expectancyR").isEmpty())
                .andExpect(jsonPath("$.profitFactor").isEmpty());
    }

    @Test
    void otherUserCannotSeeStats() throws Exception {
        send(HttpMethod.GET, accountOfA + "/stats", tokenB, null).andExpect(status().isNotFound());
    }

    @Test
    void periodUsesTheTimezoneOfTheUser() throws Exception {
        closedTrade(98, 104, "2026-12-21T10:00:00Z");
        closedTrade(98, 98, "2026-12-31T23:30:00Z");

        send(HttpMethod.GET, accountOfA + "/stats?from=2026-12-01&to=2026-12-31", tokenA, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closedTrades").value(1))
                .andExpect(jsonPath("$.totalPnlCents").value(19800));

        send(HttpMethod.GET, accountOfA + "/stats?from=2027-01-01", tokenA, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closedTrades").value(1))
                .andExpect(jsonPath("$.totalPnlCents").value(-10200));
    }

    @Test
    void fromAfterToReturns400() throws Exception {
        send(HttpMethod.GET, accountOfA + "/stats?from=2026-12-31&to=2026-12-01", tokenA, null)
                .andExpect(status().isBadRequest());
    }

    @Test
    void equityCurveIsSortedByClosingDate() throws Exception {
        closedTrade(98, 98, "2026-12-23T10:00:00Z");
        closedTrade(98, 104, "2026-12-21T10:00:00Z");

        send(HttpMethod.GET, accountOfA + "/equity-curve", tokenA, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startingBalanceCents").value(1000000))
                .andExpect(jsonPath("$.maxDrawdownPct").value(1.0))
                .andExpect(jsonPath("$.points.length()").value(2))
                .andExpect(jsonPath("$.points[0].closedAt").value("2026-12-21T10:00:00Z"))
                .andExpect(jsonPath("$.points[0].balanceCents").value(1019800))
                .andExpect(jsonPath("$.points[0].drawdownPct").value(0.0))
                .andExpect(jsonPath("$.points[1].balanceCents").value(1009600))
                .andExpect(jsonPath("$.points[1].drawdownPct").value(1.0));
    }

    @Test
    void newAccountHasEmptyEquityCurve() throws Exception {
        send(HttpMethod.GET, accountOfA + "/equity-curve", tokenA, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startingBalanceCents").value(1000000))
                .andExpect(jsonPath("$.maxDrawdownPct").value(0.0))
                .andExpect(jsonPath("$.points.length()").value(0));
    }

    @Test
    void otherUserCannotSeeEquityCurve() throws Exception {
        send(HttpMethod.GET, accountOfA + "/equity-curve", tokenB, null).andExpect(status().isNotFound());
    }

    private void closedTrade(Integer stop, int exitPrice) throws Exception {
        closedTrade(stop, exitPrice, "2026-12-21T10:00:00Z");
    }

    private void closedTrade(Integer stop, int exitPrice, String closedAt) throws Exception {
        Long id = idOf(send(HttpMethod.POST, tradesOfA, tokenA, trade("LONG", 100, stop, null)));
        send(HttpMethod.POST, "/api/trades/" + id + "/close", tokenA, close(exitPrice, closedAt))
                .andExpect(status().isOk());
    }
}
