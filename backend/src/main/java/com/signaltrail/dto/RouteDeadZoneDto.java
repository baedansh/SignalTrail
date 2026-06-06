package com.signaltrail.dto;

public record RouteDeadZoneDto(
    String trainNumber,
    long totalReports,
    long deadZoneReports,
    double deadZonePercent,
    String severity
) {}
