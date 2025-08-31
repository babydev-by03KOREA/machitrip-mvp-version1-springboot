package com.machitrip.mvp.v1.store;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Map;

@Document("v1_places")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDoc {
    @Id
    private String id;                 // Google place_id
    private String name;
    private String description;            // editorial_summary.overview
    private String formattedAddress;
    private GeoJsonPoint location;         // (lng,lat)
    private List<String> types;
    private Double rating;
    private Integer userRatingsTotal;
    private Boolean openNow;
    private String website;
    private String phone;
    private List<Map<String, Object>> photos;  // {ref,url,width,height}
    private List<String> tags;                // ["nagasaki","seed"]
    private String source;                    // "google-places"
    private String createdAt;
    private String updatedAt;
}