package com.market_decision_engine.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Service
@Primary
public class NseIndiaService implements MarketDataProvider {

    private static final Logger logger = LoggerFactory.getLogger(NseIndiaService.class);
    private static final String NSE_API_URL = "https://www.nseindia.com/api/allIndices";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public NseIndiaService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Cacheable(value = "nseIndices", key = "#symbol")
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public Map<String, Double> getHistoricalClosingPrices(String symbol, int months) {
        // NSE API returns a snapshot of all indices.
        // We fetch the whole list, find our symbol, and construct a valid price map
        // from available data points.

        logger.info("Fetching indices data from NSE India for {}", symbol);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent",
                    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            headers.set("Accept", "application/json, text/plain, */*");
            headers.set("Accept-Language", "en-US,en;q=0.9");

            // Note: In a real production environment, we might need to hit the homepage
            // first to get cookies.
            // For this implementation, we try direct access.

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(NSE_API_URL, HttpMethod.GET, entity, String.class);

            return parseNseResponse(response.getBody(), symbol);

        } catch (Exception e) {
            logger.error("Failed to fetch data from NSE: {}", e.getMessage());
            return new HashMap<>();
        }
    }

    private Map<String, Double> parseNseResponse(String jsonResponse, String symbol) {
        Map<String, Double> prices = new HashMap<>();
        String nseSymbol = mapToNseSymbol(symbol);

        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode dataArray = root.get("data");

            if (dataArray == null)
                return prices;

            for (Iterator<JsonNode> it = dataArray.elements(); it.hasNext();) {
                JsonNode indexNode = it.next();
                String indexName = indexNode.get("index").asText();
                String indexSymbol = indexNode.get("indexSymbol").asText();

                if (nseSymbol.equalsIgnoreCase(indexName) || nseSymbol.equalsIgnoreCase(indexSymbol)) {
                    // Extract available data points
                    // We map them to dates so the Indicators can "find" them.

                    // 1. Current Price (Today)
                    double last = indexNode.get("last").asDouble();
                    // Used generic "today" date or specific date if available
                    // The sample response has "timestamp" usually in meta, but individual records
                    // have "last".
                    // We'll use LocalDate.now() for 'last'
                    prices.put(LocalDate.now().toString(), last);

                    // 2. Previous Close
                    // double prevClose = indexNode.get("previousClose").asDouble();
                    // prices.put(LocalDate.now().minusDays(1).toString(), prevClose);

                    // 3. One Month Ago
                    if (indexNode.has("oneMonthAgoVal") && indexNode.has("date30dAgo")) {
                        double val = indexNode.get("oneMonthAgoVal").asDouble();
                        String dateStr = indexNode.get("date30dAgo").asText(); // "02-Dec-2025"
                        LocalDate date = parseNseDate(dateStr);
                        if (date != null)
                            prices.put(date.toString(), val);
                    }

                    // 4. One Year Ago
                    if (indexNode.has("oneYearAgoVal") && indexNode.has("date365dAgo")) {
                        double val = indexNode.get("oneYearAgoVal").asDouble();
                        String dateStr = indexNode.get("date365dAgo").asText(); // "01-Jan-2025"
                        LocalDate date = parseNseDate(dateStr);
                        if (date != null)
                            prices.put(date.toString(), val);
                    }

                    // 5. One Week Ago
                    if (indexNode.has("oneWeekAgoVal") && indexNode.has("oneWeekAgo")) { // Field name might vary,
                                                                                         // checking sample
                        // Sample has "oneWeekAgo": "26-Dec-2025" and "oneWeekAgoVal": 68961.05
                        double val = indexNode.get("oneWeekAgoVal").asDouble();
                        String dateStr = indexNode.get("oneWeekAgo").asText();
                        LocalDate date = parseNseDate(dateStr);
                        if (date != null)
                            prices.put(date.toString(), val);
                    }

                    break;
                }
            }
        } catch (Exception e) {
            logger.error("Error parsing NSE JSON", e);
        }

        return prices;
    }

    private LocalDate parseNseDate(String dateStr) {
        // Format: "01-Jan-2025"
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy", java.util.Locale.ENGLISH);
            return LocalDate.parse(dateStr, formatter);
        } catch (Exception e) {
            return null;
        }
    }

    private String mapToNseSymbol(String symbol) {
        if ("NIFTY".equalsIgnoreCase(symbol))
            return "NIFTY 50";
        if ("BANKNIFTY".equalsIgnoreCase(symbol) || "BANKING".equalsIgnoreCase(symbol))
            return "NIFTY BANK";

        // Sectors
        if ("IT".equalsIgnoreCase(symbol))
            return "NIFTY IT";
        if ("AUTO".equalsIgnoreCase(symbol))
            return "NIFTY AUTO";
        if ("FMCG".equalsIgnoreCase(symbol))
            return "NIFTY FMCG";
        if ("PHARMA".equalsIgnoreCase(symbol))
            return "NIFTY PHARMA";
        if ("METAL".equalsIgnoreCase(symbol))
            return "NIFTY METAL";
        if ("REALTY".equalsIgnoreCase(symbol))
            return "NIFTY REALTY";
        if ("ENERGY".equalsIgnoreCase(symbol))
            return "NIFTY ENERGY";
        if ("INFRA".equalsIgnoreCase(symbol))
            return "NIFTY INFRA";
        if ("MEDIA".equalsIgnoreCase(symbol))
            return "NIFTY MEDIA";

        return symbol; // Fallback
    }
}
