package com.signaltrail.dto;

public record CarrierComparisonDto(
    String carrier,
    long totalReports,
    long noNetworkReports,
    double noNetworkPercent,
    double averageSignalStrength,
    long uniqueDevices
) {}
