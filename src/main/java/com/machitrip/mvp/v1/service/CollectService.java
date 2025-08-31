package com.machitrip.mvp.v1.service;

import com.machitrip.mvp.v1.google.GooglePlaceClient;
import com.machitrip.mvp.v1.google.dto.PlaceCommon;
import com.machitrip.mvp.v1.google.dto.PlaceDetailsResponse;
import com.machitrip.mvp.v1.store.PlaceDoc;
import com.machitrip.mvp.v1.store.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CollectService {
    private final GooglePlaceClient client;
    private final PlaceRepository repo;

    public int collectAndSave(List<String> queries, int pagesPerQuery, int maxWidth, boolean overwrite) {
        final String now = Instant.now().toString();
        var collected = new LinkedHashMap<String, PlaceDetailsResponse.Result>(); // place_id de-dupe

        for (String q : queries) {
            String token = null;
            for (int p = 0; p < pagesPerQuery; p++) {
                var res = client.textSearch(q, token);
                if (res == null || res.getResults() == null) break;

                for (PlaceCommon x : res.getResults()) {
                    // 1) ko 우선
                    var det = client.details(x.getPlace_id(), "ko");
                    // 2) 설명이 없으면 en 폴백
                    if (det == null || det.getResult() == null ||
                            det.getResult().getEditorial_summary() == null) {
                        var en = client.details(x.getPlace_id(), "en");
                        if (en != null && en.getResult() != null) det = en;
                    }
                    if (det != null && det.getResult() != null) {
                        collected.put(det.getResult().getPlace_id(), det.getResult());
                    }
                }

                token = res.getNext_page_token();
                if (token == null) break;
                sleep(2500);
            }
        }

        int saved = 0;

        for (var r : collected.values()) {
            var loc = (r.getGeometry() != null) ? r.getGeometry().getLocation() : null;
            if (loc == null) continue;

            String photoUrl = null;
            var firstPhoto = (r.getPhotos() != null && !r.getPhotos().isEmpty()) ? r.getPhotos().get(0) : null;
            if (firstPhoto != null && firstPhoto.getPhoto_reference() != null) {
                photoUrl = client.buildPhotoUrl(firstPhoto.getPhoto_reference(), maxWidth);
            }

            // overwrite=false면 존재 시 스킵
            if (!overwrite && repo.existsById(r.getPlace_id())) {
                continue;
            }

            // overwrite=true면 기존 createdAt 보존
            String createdAt = now;
            if (overwrite) {
                var existing = repo.findById(r.getPlace_id());
                if (existing.isPresent() && existing.get().getCreatedAt() != null) {
                    createdAt = existing.get().getCreatedAt();
                }
            }

            var desc = (r.getEditorial_summary() != null)
                    ? r.getEditorial_summary().getOverview()
                    : null;

            var doc = PlaceDoc.builder()
                    .id(r.getPlace_id())
                    .name(r.getName())
                    .description(desc)
                    .formattedAddress(r.getFormatted_address())
                    .location(new GeoJsonPoint(loc.getLng(), loc.getLat())) // (lng,lat)
                    .types(r.getTypes())
                    .rating(r.getRating())
                    .userRatingsTotal(r.getUser_ratings_total())
                    .openNow(r.getOpening_hours() != null ? r.getOpening_hours().getOpen_now() : null)
                    .website(r.getWebsite())
                    .phone(r.getInternational_phone_number())
                    .photos(photoMaps(r, photoUrl))
                    .tags(List.of("nagasaki","seed"))
                    .source("google-places")
                    .createdAt(createdAt)
                    .updatedAt(now)
                    .build();

            repo.save(doc);
            saved++;
        }

        return saved;
    }

    private static List<Map<String,Object>> photoMaps(PlaceDetailsResponse.Result r, String firstUrl) {
        if (r.getPhotos() == null || r.getPhotos().isEmpty()) {
            return (firstUrl == null) ? List.of() : List.of(Map.of("url", firstUrl));
        }
        List<Map<String,Object>> out = new ArrayList<>(r.getPhotos().size());
        for (int i = 0; i < r.getPhotos().size(); i++) {
            var p = r.getPhotos().get(i);
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("ref", p.getPhoto_reference());
            if (i == 0 && firstUrl != null) m.put("url", firstUrl);
            if (p.getWidth() != null) m.put("width", p.getWidth());
            if (p.getHeight() != null) m.put("height", p.getHeight());
            out.add(m);
        }
        return out;
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

}
