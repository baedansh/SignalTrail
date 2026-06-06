package com.signaltrail.dto;

import com.signaltrail.entity.*;
import java.time.Instant;

public record NetworkReportResponse(
    Long id,
    Carrier carrier,
    String deviceModel,
    SignalStatus signalStatus,
    Integer signalStrengthDbm,
    NetworkType networkType,
    Double latitude,
    Double longitude,
    String trainNumber,
    String snappedTrainNumber,
    Integer snappedSegmentIndex,
    Double distanceFromRouteKm,
    Boolean onRoute,
    String remarks,
    boolean verified,
    Instant createdAt
) {}
