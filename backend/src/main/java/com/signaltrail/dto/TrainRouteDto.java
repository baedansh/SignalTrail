package com.signaltrail.dto;

import java.util.List;

public record TrainRouteDto(
    Long id,
    String trainNumber,
    String trainName,
    String sourceStation,
    String destinationStation,
    Double totalDistanceKm,
    Integer scheduledDurationMinutes,
    List<RoutePointDto> points
) {}
