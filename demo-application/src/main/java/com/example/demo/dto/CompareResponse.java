package com.example.demo.dto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompareResponse {

    private Map<String, Object> config;

    private String token;

    private List<Map<String, Object>> baseDiffs;

    private List<Map<String, Object>> targetDiffs;

    private List<Map<String, Object>> comments;
}
