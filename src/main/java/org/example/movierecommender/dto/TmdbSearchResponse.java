package org.example.movierecommender.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TmdbSearchResponse {
    private int page;
    private List<TmdbMovieDto> results;
}
