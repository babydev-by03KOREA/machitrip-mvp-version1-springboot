package com.machitrip.mvp.v1.google.dto;

import lombok.Data;

import java.util.List;

@Data
public class PlaceCommon {
    private String place_id;
    private String name;
    private String formatted_address;
    private Geometry geometry;
    private Double rating;
    private Integer user_ratings_total;
    private List<String> types;
    private OpeningHours opening_hours;
    private List<Photo> photos;

    @Data public static class Geometry { private Location location; }
    @Data public static class Location { private double lat; private double lng; }
    @Data public static class OpeningHours { private Boolean open_now; }
    @Data public static class Photo { private Integer height; private Integer width; private String photo_reference; }
}
