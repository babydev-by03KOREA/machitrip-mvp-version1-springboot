package com.machitrip.mvp.v1.api.dto;

public record PlaceMarkerDto(
        String id,
        String title,
        String category,
        Double lat,
        Double lng,
        String imageUrl
) {
}
