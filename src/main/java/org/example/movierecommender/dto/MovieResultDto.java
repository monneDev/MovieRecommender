package org.example.movierecommender.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MovieResultDto {
    private long id;
    private String title;
    private String overview;
    private String posterUrl;
    private double rating;
    private String release;
    private List<String> genres;
    private List<TmdbProviderDto> providers;

    public MovieResultDto(TmdbMovieDto dto, String type) {
        this.id = dto.getId();
        this.title = "movie".equalsIgnoreCase(type) ? dto.getTitle() : dto.getName();
        this.overview = dto.getOverview();
        this.posterUrl = dto.getPoster_path() != null ? "https://image.tmdb.org/t/p/w500" + dto.getPoster_path() : null;
        this.rating = dto.getVote_average();
        this.release = dto.getRelease_date();
        this.genres = dto.getGenres();
    }
}
