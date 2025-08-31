package com.machitrip.mvp.v1.api.service;

import com.machitrip.mvp.v1.api.dto.PlaceMarkerDto;
import com.machitrip.mvp.v1.store.PlaceDoc;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Box;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaceMapService {
    private final MongoTemplate mongo;

    // 지도 화면(BBOX) 기준
    public List<PlaceMarkerDto> findWithinBBox(
            double north, double south, double east, double west, int limit) {

        Box box = new Box(new Point(west, south), new Point(east, north)); // (lng,lat)

        Query q = Query.query(Criteria.where("location").within(box))
                .limit(Math.min(limit, 500));
        // ✅ fields()는 별도로 호출 (체이닝 X)
        q.fields()
                .include("_id")
                .include("name")
                .include("types")
                .include("location")
                .include("photos");

        List<PlaceDoc> docs = mongo.find(q, PlaceDoc.class, "v1_places");
        return docs.stream().map(this::toMarker).toList();
    }

    // 반경 검색(현재 위치 중심)
    public List<PlaceMarkerDto> findNear(double lat, double lng, double radiusKm, int limit) {
        Query q = Query.query(
                Criteria.where("location")
                        .nearSphere(new Point(lng, lat))
                        .maxDistance(radiusKm / 6378.137) // km -> 라디안
        ).limit(Math.min(Math.max(limit, 1), 500));

        q.fields()
                .include("_id")
                .include("name")
                .include("types")
                .include("location")
                .include("photos");

        List<PlaceDoc> docs = mongo.find(q, PlaceDoc.class, "v1_places");
        return docs.stream().map(this::toMarker).toList();
    }

    private PlaceMarkerDto toMarker(PlaceDoc d) {
        String category = (d.getTypes() != null && !d.getTypes().isEmpty())
                ? prettyType(d.getTypes().get(0)) : "Spot";
        Double lat = d.getLocation() != null ? d.getLocation().getY() : null; // GeoJSON: (lng,lat)
        Double lng = d.getLocation() != null ? d.getLocation().getX() : null;

        String image = null;
        if (d.getPhotos() != null && !d.getPhotos().isEmpty()) {
            Object u = d.getPhotos().get(0).get("url");
            if (u != null) image = u.toString();
        }
        return new PlaceMarkerDto(d.getId(), d.getName(), category, lat, lng, image);
    }

    private String prettyType(String t) {
        return switch (t) {
            case "tourist_attraction" -> "Attraction";
            case "museum" -> "Museum";
            case "church" -> "Religious Site";
            case "park" -> "Park";
            default -> "Scenic Spot";
        };
    }
}
