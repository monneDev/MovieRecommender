package org.example.movierecommender.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TmdbProviderDto {

    private String name;
    private String logoPath;
    private String type;

    public TmdbProviderDto(String name, String logoPath, String type) {
        this.name = name;
        this.logoPath = logoPath;
        this.type = type;
    }
}
