package org.example.movierecommender.controller;

import org.example.movierecommender.dto.MovieResultDto;
import org.example.movierecommender.service.RecommendationService;
import org.example.movierecommender.service.TmdbProviderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin("*")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final TmdbProviderService tmdbProviderService;

    public RecommendationController(RecommendationService recommendationService, TmdbProviderService tmdbProviderService) {
        this.recommendationService = recommendationService;
        this.tmdbProviderService = tmdbProviderService;
    }

    @GetMapping("/recommend")
    public List<MovieResultDto> findByTitles(@RequestParam String userPrompt,
                                             @RequestParam int count,
                                             @RequestParam String type) {

        List<MovieResultDto> results = recommendationService.recommend(userPrompt, count, type);
        return tmdbProviderService.findWatchProviders(results, type);
    }
}
