package com.machitrip.mvp.v1.google;

import com.machitrip.mvp.v1.google.dto.PlaceDetailsResponse;
import com.machitrip.mvp.v1.google.dto.TextSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class GooglePlaceClient {
    private final WebClient.Builder builder;

    @Value("${google.places.apiKey}")
    private String apiKey;
    @Value("${google.places.baseUrl}")
    private String baseUrl;

    private WebClient client() { return builder.baseUrl(baseUrl).build(); }

    public TextSearchResponse textSearch(String query, String pagetoken) {
        var uriBuilder = client().get().uri(u -> {
            var b = u.path("/textsearch/json").queryParam("key", apiKey);
            if (pagetoken == null) b.queryParam("query", query);
            else b.queryParam("pagetoken", pagetoken);
            return b.build();
        });
        return uriBuilder.accept(MediaType.APPLICATION_JSON).retrieve()
                .bodyToMono(TextSearchResponse.class).block();
    }

    public PlaceDetailsResponse details(String placeId, String language) {
        // editorial_summary, photos 포함해서 요청
        String fields = String.join(",",
                "place_id","name","geometry","formatted_address","types",
                "rating","user_ratings_total","opening_hours",
                "photos","website","international_phone_number","editorial_summary"
        );
        return client().get().uri(u -> u.path("/details/json")
                        .queryParam("place_id", placeId)
                        .queryParam("fields", fields)
                        .queryParam("language", language)
                        .queryParam("key", apiKey).build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve().bodyToMono(PlaceDetailsResponse.class).block();
    }

    public String buildPhotoUrl(String photoReference, int maxWidth) {
        return baseUrl + "/photo?maxwidth=" + maxWidth + "&photoreference=" + photoReference + "&key=" + apiKey;
    }
}
