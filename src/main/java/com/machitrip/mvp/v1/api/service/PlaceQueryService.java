package com.machitrip.mvp.v1.api.service;

import com.machitrip.mvp.v1.api.dto.PlaceCardDto;
import com.machitrip.mvp.v1.store.PlaceDoc;
import com.machitrip.mvp.v1.store.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlaceQueryService {
    private final PlaceRepository repo;

    public Page<PlaceCardDto> page(int page, int size) {
        // 평점/리뷰 수 기준으로 보기 좋게 정렬 (없으면 name)
        var sort = Sort.by(Sort.Order.desc("rating"), Sort.Order.desc("userRatingsTotal"), Sort.Order.asc("name"));
        var pageable = PageRequest.of(page, size, sort);
        return repo.findAllBy(pageable).map(this::toCard);
    }

    private PlaceCardDto toCard(PlaceDoc d) {
        // category: 우선 doc.category 필드, 없으면 types에서 파생
        String category = (d.getTypes() != null && !d.getTypes().isEmpty())
                ? prettyType(d.getTypes().get(0))
                : "Scenic Spot";

        // subtitle: description 있으면 사용, 없으면 주소나 기본 문구
        String subtitle =
                notBlank(d.getDescription()) ? trimLen(d.getDescription(), 90) :
                        formatRating(d.getRating(), d.getUserRatingsTotal()).orElse(null);
        if (!notBlank(subtitle)) {
            subtitle = notBlank(d.getFormattedAddress())
                    ? trimLen(d.getFormattedAddress(), 90)
                    : category;
        }


        // imageUrl: doc.imageUrl 없으면 photos[0].url 참고
        String image = null;
        if (d.getPhotos() != null && !d.getPhotos().isEmpty()) {
            Object u = d.getPhotos().get(0).get("url");
            if (u != null) image = u.toString();
        }

        Double lat = (d.getLocation() != null) ? d.getLocation().getY() : null;
        Double lng = (d.getLocation() != null) ? d.getLocation().getX() : null;

        return new PlaceCardDto(
                d.getId(),
                category,
                d.getName(),
                subtitle,
                image,
                lat,
                lng
        );
    }

    // types → 사람이 읽기 좋은 카테고리 이름 변환
    private String prettyType(String t) {
        return switch (t) {
            case "tourist_attraction" -> "Attraction";
            case "museum" -> "Museum";
            case "church" -> "Religious Site";
            case "park" -> "Park";
            case "landmark" -> "Cultural Landmark";
            default -> "Scenic Spot";
        };
    }

    private boolean notBlank(String s){ return s!=null && !s.isBlank(); }
    private String trimLen(String s, int max){ return s.length()<=max ? s : s.substring(0, max-1) + "…"; }
    private Optional<String> formatRating(Double rating, Integer reviews){
        if (rating==null || rating<=0) return Optional.empty();
        String r = String.format("★ %.1f", rating);
        if (reviews!=null && reviews>0) {
            String k = reviews >= 1000 ? String.format("%.1fk", reviews/1000.0) : String.valueOf(reviews);
            r += " · " + k + " reviews";
        }
        return Optional.of(r);
    }
}
