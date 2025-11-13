package org.example.movierecommender.model;

import lombok.Getter;
import lombok.Setter;
import org.example.movierecommender.dto.TmdbGenreDto;

import java.util.List;

@Getter
@Setter
public class TmdbGenreResponse {

    private List<TmdbGenreDto> genres;
}
