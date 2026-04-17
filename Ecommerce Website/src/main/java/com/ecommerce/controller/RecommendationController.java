package com.ecommerce.controller;

import com.ecommerce.dto.RecommendationResponse;
import com.ecommerce.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/{userId}")
    @Operation(summary = "Get AI product recommendations for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recommendations fetched successfully")
    })
    public RecommendationResponse getRecommendations(@PathVariable Long userId) {
        return recommendationService.getRecommendations(userId);
    }
}