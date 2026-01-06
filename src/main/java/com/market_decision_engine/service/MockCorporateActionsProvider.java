package com.market_decision_engine.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class MockCorporateActionsProvider implements CorporateActionsProvider {

    @Override
    public Map<String, List<LocalDate>> getRecentResultDates(List<String> symbols, int lookbackMonths) {
        Map<String, List<LocalDate>> events = new HashMap<>();

        // Simulating result dates for typical Indian quarters (Jan, Apr, Jul, Oct)
        // Adjusting to be somewhat recent based on current mocked "now" or actual now.
        // Assuming "Now" is Jan 2026 as per system prompt metadata

        // Q3 Results typically start Jan 10th
        // Q2 Results were Oct

        LocalDate today = LocalDate.now();

        for (String symbol : symbols) {
            List<LocalDate> dates = new ArrayList<>();
            // Mock logic: Assign a random date in Oct 2025 and Jan 2026 if valid

            // Example: Oct 15-25, 2025
            dates.add(LocalDate.of(2025, 10, 15 + (Math.abs(symbol.hashCode()) % 10)));

            // If we are deep into Jan 2026, maybe some have announced
            if (today.getMonthValue() == 1 && today.getDayOfMonth() > 10) {
                dates.add(LocalDate.of(2026, 1, 10 + (Math.abs(symbol.hashCode()) % 5)));
            }

            events.put(symbol, dates);
        }
        return events;
    }
}
