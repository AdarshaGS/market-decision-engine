package com.market_decision_engine.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface CorporateActionsProvider {
    /**
     * Returns a map of Symbol -> List of Result Dates (past 3-6 months)
     */
    Map<String, List<LocalDate>> getRecentResultDates(List<String> symbols, int lookbackMonths);
}
