package com.signaltrail.dto;

public record RoutePointDto(
    Integer pointOrder,
    String stationCode,
    String stationName,
    Double latitude,
    Double longitude,
    Double distanceFromSourceKm,
    String scheduledArrival,
    String scheduledDeparture,
    Integer dayNumber
) {}
