package com.machitrip.mvp.v1.runner;

import com.machitrip.mvp.v1.service.CollectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("collect") // 실행 시 --spring.profiles.active=collect
@Slf4j
@RequiredArgsConstructor
public class CollectRunner implements CommandLineRunner {
    private final CollectService service;

    @Override
    public void run(String... args) {
        // ★ 수동 Seed 없음: 쿼리 키워드만 정의 → API로 자동 수집
        var queries = List.of(
                "Nagasaki attractions",
                "Nagasaki museum",
                "Nagasaki scenic spot",
                "Nagasaki cathedral",
                "長崎 観光地",
                "長崎 博物館",
                "長崎 展望台",
                "나가사키 관광지",
                "나가사키 박물관",
                "나가사키 전망대",
                "나가사키 맛집",
                "나가사키 카페"
        );
        int saved = service.collectAndSave(queries, /*pagesPerQuery*/ 2, /*photoWidth*/ 1200, /*overwrite*/ false);
        log.info("Saved documents: {}", saved);
    }
}