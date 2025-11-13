package org.example.movierecommender.service;

import org.example.movierecommender.dto.CountryProviders;
import org.example.movierecommender.dto.MovieResultDto;
import org.example.movierecommender.dto.TmdbProviderDto;
import org.example.movierecommender.model.ProviderDetails;
import org.example.movierecommender.model.TmdbProviderResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class TmdbProviderService {

    private final WebClient webClient;

    @Value("${tmdb.api.key}")
    private String tmdbKey;

    @Autowired
    public TmdbProviderService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("https://api.themoviedb.org/3")
                .build();
    }

    public List<MovieResultDto> findWatchProviders(List<MovieResultDto> result, String type) {

        for (MovieResultDto dto : result) {
            TmdbProviderResponse response = fetchWatchProviders(type, dto.getId());

            // Hvis du kun vil bruge DK:
            List<TmdbProviderDto> providers = mapToSimpleProviders(response, "DK");

            dto.setProviders(providers);
        }

        return result;
    }

    private TmdbProviderResponse fetchWatchProviders(String type, Long tmdbId) {

        String url = String.format(
                "/%s/%s/watch/providers?api_key=%s",
                type, tmdbId, tmdbKey
        );

        return webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(TmdbProviderResponse.class)
                .block();
    }

    private List<TmdbProviderDto> mapToSimpleProviders(TmdbProviderResponse response, String countryCode) {
        if (response == null || response.getResults() == null) {
            return List.of();
        }

        CountryProviders countryProviders = response.getResults().get(countryCode);
        if (countryProviders == null) {
            return List.of();
        }

        List<TmdbProviderDto> list = new ArrayList<>();

        // flatrate
        if (countryProviders.getFlatrate() != null) {
            int count = 0;
            for (ProviderDetails p : countryProviders.getFlatrate()) {
                if (count >= 3) break;
                list.add(new TmdbProviderDto(
                        p.getProvider_name(),
                        p.getLogo_path(),
                        "flatrate"
                ));
                count++;
            }
        }

        // rent
        if (countryProviders.getRent() != null) {
            int count = 0;
            for (ProviderDetails p : countryProviders.getRent()) {
                if (count >= 3) break;
                list.add(new TmdbProviderDto(
                        p.getProvider_name(),
                        p.getLogo_path(),
                        "rent"
                ));
                count++;
            }
        }

        // buy
        if (countryProviders.getBuy() != null) {
            int count = 0;
            for (ProviderDetails p : countryProviders.getBuy()) {
                if (count >= 3) break;
                list.add(new TmdbProviderDto(
                        p.getProvider_name(),
                        p.getLogo_path(),
                        "buy"
                ));
                count++;
            }
        }

        return list;
    }
}
