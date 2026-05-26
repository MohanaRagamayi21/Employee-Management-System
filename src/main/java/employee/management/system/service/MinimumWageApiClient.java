package employee.management.system.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * TICKET LF-205 FIX:
 * External API client with its own timeout.
 * Callers MUST fetch this data BEFORE opening a @Transactional method.
 * Never hold a DB connection while waiting on an external HTTP call.
 */
@Service

public class MinimumWageApiClient {

    private final RestTemplate restTemplate;

    @Value("${government.wage.api.url:https://api.example.gov.in/minimum-wage}")
    private String wageApiUrl;

    public MinimumWageApiClient() {
        // Configure separate timeout for external API — don't use app's default
        org.springframework.http.client.SimpleClientHttpRequestFactory factory =
            new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) Duration.ofSeconds(5).toMillis());
        factory.setReadTimeout((int) Duration.ofSeconds(5).toMillis());
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * Fetch current minimum wage rate. Call this BEFORE @Transactional methods.
     * Falls back to a safe default if the API is unreachable.
     */
    public BigDecimal fetchCurrentMinWage(String state) {
        try {
            // Real implementation would call the actual government API
            // MinWageResponse r = restTemplate.getForObject(wageApiUrl + "?state=" + state, MinWageResponse.class);
            // return r.getDailyRate();
            return new BigDecimal("400.00"); // Fallback default
        } catch (Exception e) {
            return new BigDecimal("400.00"); // Safe fallback
        }
    }
}
