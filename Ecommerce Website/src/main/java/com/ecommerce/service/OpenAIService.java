package com.ecommerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {

    private final WebClient webClient;

    // Inject API Key from application.properties
    public OpenAIService(@Value("${openai.api.key}") String openAiKey) {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openai.com/v1/chat/completions")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + openAiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public List<Long> getRecommendedProducts(List<Long> purchasedProductIds) {

        // Create prompt (structured for JSON response)
        String prompt = "User purchased product IDs: " + purchasedProductIds +
                ". Recommend 5 similar product IDs strictly in JSON format like: [1,2,3,4,5]. Do not include any explanation.";

        // Request body
        Map<String, Object> requestBody = Map.of(
                "model", "gpt-4o-mini",
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "max_tokens", 50,
                "temperature", 0.7
        );

        // Call OpenAI API
        Map response = webClient.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        // Extract content safely
        String content = extractContent(response);

        // Convert JSON string → List<Long>
        return parseJsonArray(content);
    }

    // Extract AI response text
    private String extractContent(Map response) {
        try {
            List choices = (List) response.get("choices");
            Map choice = (Map) choices.get(0);
            Map message = (Map) choice.get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            throw new RuntimeException("Error parsing OpenAI response", e);
        }
    }

    // Convert "[1,2,3]" → List<Long>
    private List<Long> parseJsonArray(String content) {
        try {
            content = content.replaceAll("[^0-9,]", "");
            return List.of(content.split(","))
                    .stream()
                    .map(Long::parseLong)
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Invalid AI response format: " + content, e);
        }
    }

    public Map<String, Object> extractSearchFilters(String query) {

        String prompt = "Extract product search filters from this query: \"" + query + "\". " +
                "Return JSON with fields: name, minPrice, maxPrice. Example: " +
                "{\"name\":\"shoes\",\"minPrice\":1000,\"maxPrice\":3000}. " +
                "Only return JSON.";

        Map<String, Object> requestBody = Map.of(
                "model", "gpt-4o-mini",
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.2
        );

        Map response = webClient.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String content = extractContent(response);

        return parseJson(content);
    }

    private Map<String, Object> parseJson(String content) {
        try {
            content = content.replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(content, Map.class);

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse AI response: " + content, e);
        }
    }

    public String generateChatResponse(String userMessage, String productData) {

        String prompt = "User asked: \"" + userMessage + "\"\n" +
                "Here are some products:\n" + productData + "\n" +
                "Respond like a helpful shopping assistant.";

        Map<String, Object> requestBody = Map.of(
                "model", "gpt-4o-mini",
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.7
        );

        Map response = webClient.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return extractContent(response);
    }

    public String generateDashboardInsights(
            BigDecimal revenue,
            Long totalOrders,
            List<String> topProducts,
            List<String> lowStockProducts) {

        String prompt = "Analyze this e-commerce data:\n" +
                "Total Revenue: " + revenue + "\n" +
                "Total Orders: " + totalOrders + "\n" +
                "Top Products: " + topProducts + "\n" +
                "Low Stock Products: " + lowStockProducts + "\n" +
                "Give short business insights.";

        Map<String, Object> requestBody = Map.of(
                "model", "gpt-4o-mini",
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.5
        );

        Map response = webClient.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return extractContent(response);
    }
}