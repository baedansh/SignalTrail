package com.signaltrail.dto;

public record RouteHeatmapSegmentDto(
    Integer segmentIndex,
    Double fromLat,
    Double fromLng,
    Double toLat,
    Double toLng,
    String status,
    Double avgSignalDbm,
    Long reportCount,
    Double confidence,
    Double distanceFromSourceKm,
    String nearestStation
) {}
