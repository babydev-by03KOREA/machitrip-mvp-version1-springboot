package com.machitrip.mvp.v1.api.controller;

import com.machitrip.mvp.v1.api.dto.PlaceCardDto;
import com.machitrip.mvp.v1.api.service.PlaceQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor
public class PlaceController {
    private final PlaceQueryService placeQueryService;

    // /api/v1/places?page=0&size=10
    @GetMapping
    public Page<PlaceCardDto> list(@RequestParam(defaultValue="0") int page,
                                   @RequestParam(defaultValue="10") int size) {
        return placeQueryService.page(page, size);
    }
}
