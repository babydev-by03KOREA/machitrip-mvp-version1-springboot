package com.machitrip.mvp.v1.api.controller;

import com.machitrip.mvp.v1.api.dto.PlaceMarkerDto;
import com.machitrip.mvp.v1.api.service.PlaceMapService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/map")
@RequiredArgsConstructor
public class MapController {
    private final PlaceMapService service;

    // 예: /api/v1/map/markers?north=32.85&south=32.60&east=129.95&west=129.75&limit=300
    @GetMapping("/markers")
    public List<PlaceMarkerDto> markersByBBox(
            @RequestParam double north,
            @RequestParam double south,
            @RequestParam double east,
            @RequestParam double west,
            @RequestParam(defaultValue = "300") int limit
    ) {
        return service.findWithinBBox(north, south, east, west, limit);
    }

    // 예: /api/v1/map/near?lat=32.7447&lng=129.8714&radiusKm=3&limit=200
    @GetMapping("/near")
    public List<PlaceMarkerDto> markersByNear(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "3") double radiusKm,
            @RequestParam(defaultValue = "200") int limit
    ) {
        return service.findNear(lat, lng, radiusKm, limit);
    }
}
