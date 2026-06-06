package com.signaltrail.dto;

public record TrainRunningStatusDto(
    String trainNumber,
    String journeyDate,
    Double currentLat,
    Double currentLng,
    Integer currentSegmentIndex,
    String lastStation,
    String nextStation,
    Integer delayMinutes,
    Double speedKmph,
    Double journeyProgressPercent,
    Integer etaToNextStationMinutes,
    String statusText
) {}
