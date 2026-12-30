package com.eventpulse.gateway;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.context.annotation.Bean;

import java.io.IOException;
import java.net.URI;
import java.util.*;

@RestController
public class GatewayController {

    private final Map<String, String> routeMap;
    private final RestClient restClient = RestClient.create();

    public GatewayController(
            @Value("${app.services.auth-url:http://localhost:8081}") String authUrl,
            @Value("${app.services.event-url:http://localhost:8082}") String eventUrl,
            @Value("${app.services.organizer-url:http://localhost:8083}") String organizerUrl,
            @Value("${app.services.ticket-url:http://localhost:8084}") String ticketUrl,
            @Value("${app.services.payment-url:http://localhost:8085}") String paymentUrl,
            @Value("${app.services.checkin-url:http://localhost:8086}") String checkinUrl,
            @Value("${app.services.notification-url:http://localhost:8087}") String notificationUrl
    ) {
        this.routeMap = new LinkedHashMap<>();
        routeMap.put("/api/auth", authUrl);
        routeMap.put("/api/events", eventUrl);
        routeMap.put("/api/categories", eventUrl);
        routeMap.put("/api/organizer", organizerUrl);
        routeMap.put("/api/bookings", ticketUrl);
        routeMap.put("/api/tickets", ticketUrl);
        routeMap.put("/api/payments", paymentUrl);
        routeMap.put("/api/checkins", checkinUrl);
        routeMap.put("/api/notifications", notificationUrl);
    }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }

    @GetMapping("/api/gateway/health")
    public Map<String, Object> aggregateHealth() {
        Map<String, String> services = new LinkedHashMap<>();
        services.put("auth-service", checkService(routeMap.get("/api/auth")));
        services.put("event-service", checkService(routeMap.get("/api/events")));
        services.put("organizer-service", checkService(routeMap.get("/api/organizer")));
        services.put("ticket-service", checkService(routeMap.get("/api/tickets")));
        services.put("payment-service", checkService(routeMap.get("/api/payments")));
        services.put("checkin-service", checkService(routeMap.get("/api/checkins")));
        services.put("notification-service", checkService(routeMap.get("/api/notifications")));
        boolean allUp = services.values().stream().allMatch("UP"::equals);
        return Map.of("gateway", "UP", "allServicesUp", allUp, "services", services);
    }

    @RequestMapping("/api/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request) throws IOException {
        String path = request.getRequestURI();
        String targetBase = resolveTarget(path);
        if (targetBase == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("{\"message\":\"No microservice route matched.\"}".getBytes());
        }

        String query = request.getQueryString();
        URI targetUri = URI.create(targetBase + path + (query != null && !query.isBlank() ? "?" + query : ""));
        HttpMethod method = HttpMethod.valueOf(request.getMethod());
        byte[] body = StreamUtils.copyToByteArray(request.getInputStream());

        RestClient.RequestBodySpec spec = restClient.method(method).uri(targetUri);

        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth != null) spec.header(HttpHeaders.AUTHORIZATION, auth);
        String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);
        if (contentType != null) spec.header(HttpHeaders.CONTENT_TYPE, contentType);
        String accept = request.getHeader(HttpHeaders.ACCEPT);
        if (accept != null) spec.header(HttpHeaders.ACCEPT, accept);

        if (body.length > 0 && method != HttpMethod.GET && method != HttpMethod.DELETE) {
            spec.body(body);
        }

        try {
            ResponseEntity<byte[]> downstream = spec.retrieve().toEntity(byte[].class);
            HttpHeaders headers = new HttpHeaders();
            if (downstream.getHeaders().getContentType() != null) {
                headers.setContentType(downstream.getHeaders().getContentType());
            }
            String disp = downstream.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
            if (disp != null) {
                headers.set(HttpHeaders.CONTENT_DISPOSITION, disp);
            }
            return new ResponseEntity<>(downstream.getBody(), headers, downstream.getStatusCode());
        } catch (HttpStatusCodeException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            return new ResponseEntity<>(ex.getResponseBodyAsByteArray(), headers, ex.getStatusCode());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(("{\"message\":\"Downstream service unreachable: " + ex.getMessage().replace("\"", "'") + "\"}").getBytes());
        }
    }

    private String resolveTarget(String path) {
        for (Map.Entry<String, String> entry : routeMap.entrySet()) {
            if (path.equals(entry.getKey()) || path.startsWith(entry.getKey() + "/")) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String checkService(String baseUrl) {
        try {
            ResponseEntity<String> res = restClient.get().uri(baseUrl + "/actuator/health").retrieve().toEntity(String.class);
            return res.getStatusCode().is2xxSuccessful() ? "UP" : "DOWN";
        } catch (Exception ex) {
            return "DOWN";
        }
    }
}
