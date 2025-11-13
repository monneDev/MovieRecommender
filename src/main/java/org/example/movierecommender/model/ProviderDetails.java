package org.example.movierecommender.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProviderDetails {

    private Integer provider_id;
    private String provider_name;
    private String logo_path;
    private Integer display_priority;
}
