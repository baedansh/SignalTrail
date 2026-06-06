package com.signaltrail.dto;
import java.util.Map;
public record AnalyticsSummaryResponse(long totalReports, Map<String, Long> reportsByCarrier, Map<String, Double> avgSignalByCarrier,
                                       Map<String, Long> deadZonesByRoute) {}
