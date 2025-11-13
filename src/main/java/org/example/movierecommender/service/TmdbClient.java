package org.example.movierecommender.service;

import org.example.movierecommender.dto.*;
import org.example.movierecommender.dto.TmdbGenreDto;
import org.example.movierecommender.dto.TmdbMovieDto;
import org.example.movierecommender.model.TmdbGenreResponse;
import org.example.movierecommender.model.TmdbProviderResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class TmdbClient {

    private final WebClient webClient;

    private Map<Integer, String> movieGenres = new HashMap<>();
    private Map<Integer, String> tvGenres = new HashMap<>();

    @Value("${tmdb.api.key}")
    private String tmdbKey;

    @Autowired
    public TmdbClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("https://api.themoviedb.org/3")
                .build();
    }

    public TmdbMovieDto findByTitles(String title, String type) {
        String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8);
        String typePath = "movie".equalsIgnoreCase(type) ? "movie" : "tv";

        String url = String.format(
                "/search/%s?query=%s&api_key=%s&language=en-US&include_adult=false&page=1",
                typePath, encodedTitle, tmdbKey
        );

        TmdbSearchResponse response = webClient.get()
                .uri(url)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(TmdbSearchResponse.class)
                .block();


        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            return null;
        }

        TmdbMovieDto dto = response.getResults().getFirst();

        Map<Integer, String> genreMap = getGenreMap(typePath);
        if (dto.getGenre_ids() != null) {
            List<String> genreNames = dto.getGenre_ids().stream()
                    .map(genreMap::get)
                    .filter(Objects::nonNull)
                    .toList();
            dto.setGenres(genreNames);
        }

        return dto;
    }

    public Map<Integer, String> getGenreMap(String type) {
        if ("movie".equalsIgnoreCase(type) && !movieGenres.isEmpty()) return movieGenres;
        if ("tv".equalsIgnoreCase(type) && !tvGenres.isEmpty()) return tvGenres;

        String genreUrl = String.format(
                "/genre/%s/list?api_key=%s&language=en-US",
                type, tmdbKey
        );

        TmdbGenreResponse genreResponse = webClient.get()
                .uri(genreUrl)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(TmdbGenreResponse.class)
                .block();

        Map<Integer, String> map = new HashMap<>();
        if (genreResponse != null && genreResponse.getGenres() != null) {
            for (TmdbGenreDto g : genreResponse.getGenres()) {
                map.put(g.getId(), g.getName());
            }
        }

        if ("movie".equalsIgnoreCase(type)) movieGenres = map;
        else tvGenres = map;

        return map;
    }

    public List<MovieResultDto> findTrending(String type, String timeWindow) {
        String url = String.format(
                "/trending/%s/%s?api_key=%s&language=en-US",
                type, timeWindow, tmdbKey
        );

        TmdbSearchResponse response = webClient.get()
                .uri(url)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(TmdbSearchResponse.class)
                .block();

        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            return null;
        }

        Map<Integer, String> genreMap = getGenreMap(type);

        List<MovieResultDto> results = new ArrayList<>();
        List<TmdbMovieDto> dtos = response.getResults();
        for (TmdbMovieDto dto : dtos) {
            if (dto.getGenre_ids() != null) {
                List<String> genreNames = dto.getGenre_ids().stream()
                        .map(genreMap::get)
                        .filter(Objects::nonNull)
                        .toList();
                dto.setGenres(genreNames);
            }
            results.add(new MovieResultDto(dto, type));
        }

        return results;
    }

}
