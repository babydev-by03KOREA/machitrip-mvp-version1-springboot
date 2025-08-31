package com.machitrip.mvp.v1.api.dto;

public record PlaceCardDto(
        String id,
        String category,        // "Historical Site"
        String title,           // "Peace Park"
        String subtitle,        // 짧은 설명(2~3줄)
        String imageUrl,         // 썸네일
        Double longitude,
        Double latitude
) {
}
