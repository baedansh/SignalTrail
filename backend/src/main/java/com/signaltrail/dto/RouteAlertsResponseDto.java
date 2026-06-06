package com.signaltrail.dto;

public record RouteAlertsResponseDto(
    String currentStatus,
    Double nextDeadZoneDistanceKm,
    Integer nextDeadZoneEtaMinutes,
    Double networkReturnDistanceKm,
    Integer networkReturnEtaMinutes,
    String message
) {}
