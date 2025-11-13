package org.example.movierecommender.service;

import org.example.movierecommender.dto.MovieResultDto;
import org.example.movierecommender.dto.TmdbMovieDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationService {

    private final OpenAiClient openAiClient;
    private final TmdbClient tmdbClient;

    public RecommendationService(OpenAiClient openAiClient, TmdbClient tmdbClient) {
        this.openAiClient = openAiClient;
        this.tmdbClient = tmdbClient;
    }

    public List<MovieResultDto> recommend(String prompt, int count, String type) {
        List<MovieResultDto> recommendations = new ArrayList<>();
        List<String> titles = openAiClient.suggestTitles(prompt, count, type);

        for (String s : titles) {
            TmdbMovieDto dto = (tmdbClient.findByTitles(s,type));
            MovieResultDto resultDto = new MovieResultDto(dto, type);
            recommendations.add(resultDto);
        }

        return recommendations;
    }
}
