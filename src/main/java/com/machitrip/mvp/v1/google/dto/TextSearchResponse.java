package com.machitrip.mvp.v1.google.dto;

import lombok.Data;
import java.util.List;

@Data
public class TextSearchResponse {
    private List<PlaceCommon> results;
    private String next_page_token;
    private String status;
}

