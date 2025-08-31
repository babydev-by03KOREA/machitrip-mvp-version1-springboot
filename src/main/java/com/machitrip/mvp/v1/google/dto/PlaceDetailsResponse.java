package com.machitrip.mvp.v1.google.dto;

import lombok.Data;

@Data
public class PlaceDetailsResponse {
    private String status;
    private Result result;

    @Data
    public static class Result extends PlaceCommon {
        private String international_phone_number;
        private String website;
        private String adr_address;
        private Editorial editorial_summary;   // ★ 설명(있으면 사용)
        @Data public static class Editorial { private String overview; }
    }
}
