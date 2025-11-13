package org.example.movierecommender.dto;

import lombok.Getter;
import lombok.Setter;
import org.example.movierecommender.model.ProviderDetails;

import java.util.List;

@Getter
@Setter
public class CountryProviders {

    private String link;
    private List<ProviderDetails> flatrate;
    private List<ProviderDetails> rent;
    private List<ProviderDetails> buy;
}
