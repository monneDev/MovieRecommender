package org.example.movierecommender.controller;

import org.example.movierecommender.service.OpenAiClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/openai")
@CrossOrigin("*")
public class OpenAiController {

    private final OpenAiClient openAiClient;

    public OpenAiController(OpenAiClient openAiClient) {
        this.openAiClient = openAiClient;
    }

    @GetMapping("/test")
    public List<String> test(
            @RequestParam(defaultValue = "I just saw Pursuit of Happiness. I like movie about real stories") String prompt,
            @RequestParam(defaultValue = "movies") String type
    ) {
        return openAiClient.suggestTitles(prompt, 5, type);
    }
}
