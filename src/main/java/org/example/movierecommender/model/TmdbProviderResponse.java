package org.example.movierecommender.model;

import lombok.Getter;
import lombok.Setter;
import org.example.movierecommender.dto.CountryProviders;

import java.util.Map;

@Getter
@Setter
public class TmdbProviderResponse {

    private Long id;
    private Map<String, CountryProviders> results;
}
