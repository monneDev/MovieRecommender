package org.example.movierecommender.controller;

import org.example.movierecommender.dto.MovieResultDto;
import org.example.movierecommender.service.TmdbClient;
import org.example.movierecommender.service.TmdbProviderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin("*")
public class TrendingMovieController {

    private final TmdbClient tmdbClient;
    private final TmdbProviderService tmdbProviderService;

    public TrendingMovieController(TmdbClient tmdbClient, TmdbProviderService tmdbProviderService) {
        this.tmdbClient = tmdbClient;
        this.tmdbProviderService = tmdbProviderService;
    }

    @GetMapping("/trending")
    public List<MovieResultDto> getTrending(
            @RequestParam String type,
            @RequestParam String timeWindow) {

        List<MovieResultDto> results = tmdbClient.findTrending(type, timeWindow);
        return tmdbProviderService.findWatchProviders(results, type);
    }
}
