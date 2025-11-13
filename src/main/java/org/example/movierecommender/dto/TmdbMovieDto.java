package org.example.movierecommender.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TmdbMovieDto {
    private long id;
    private String title;
    private String name;
    private String overview;
    private String poster_path;
    private Double vote_average;
    private String release_date;
    private List<Integer> genre_ids;
    private List<String> genres;


}