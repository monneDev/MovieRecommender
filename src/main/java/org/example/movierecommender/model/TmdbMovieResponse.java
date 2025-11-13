package org.example.movierecommender.model;

import lombok.Getter;
import lombok.Setter;
import org.example.movierecommender.dto.TmdbMovieDto;

import java.util.List;

@Getter
@Setter
public class TmdbMovieResponse {
    private int page;
    private List<TmdbMovieDto> results;
}
