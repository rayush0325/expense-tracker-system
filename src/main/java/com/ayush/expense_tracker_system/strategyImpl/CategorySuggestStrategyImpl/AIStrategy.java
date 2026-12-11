package com.ayush.expense_tracker_system.strategyImpl.CategorySuggestStrategyImpl;

import com.ayush.expense_tracker_system.dto.response.CategoryResponse;
import com.ayush.expense_tracker_system.service.CategoryService;
import com.ayush.expense_tracker_system.strategy.CategorySuggestStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Component("aiStrategy")
public class AIStrategy implements CategorySuggestStrategy {

    private final CategoryService categoryService;
    private final ObjectMapper objectMapper;

    public AIStrategy(CategoryService categoryService, ObjectMapper objectMapper) {
        this.categoryService = categoryService;
        this.objectMapper = objectMapper;
    }

    @Value("${api.key}")
    private String APIKey;

    @Value("${model.name}")
    private String modelName;

    @Value("${api.base.url}")
    private String apiBaseUrl;

    @Override
    public String suggestCategory(String description) {
        List<CategoryResponse> categoryResponses = categoryService.getAllCategories();

        if (categoryResponses.isEmpty()){
            return "NONE";
        }

        List<String> categories = categoryResponses.stream()
                .map(categoryResponse -> categoryResponse.getName())
                .toList();


        String prompt = String.format("""
                Classify the description into one of these categories: %s.
                Description: %s
                Return only the category name. If none apply, return NONE.
                """, categories.toString(), description);


        String jsonBody = convertToJson(Map.of(
                "model", modelName,
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                )
        ));

        String authorization = String.format("Bearer %s", APIKey);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", authorization)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response = makeApiCall(request, client);
        JsonNode root = convertToJsonNode(response.body());


        String categoryName = root.get("choices")
                .get(0)
                .get("message")
                .get("content").asString();


        return categoryName;
    }

    private String convertToJson(Object object) {
        return objectMapper.writeValueAsString(object);
    }

    private JsonNode convertToJsonNode(String body){
        return objectMapper.readTree(body);
    }

    private HttpResponse<String> makeApiCall(HttpRequest request, HttpClient client){
        try {
            return client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
