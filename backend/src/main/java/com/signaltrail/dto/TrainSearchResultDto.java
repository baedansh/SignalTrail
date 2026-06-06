package com.signaltrail.dto;

public record TrainSearchResultDto(
    String trainNumber,
    String trainName,
    String sourceStation,
    String destinationStation,
    Double totalDistanceKm,
    Integer scheduledDurationMinutes
) {}
