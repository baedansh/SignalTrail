package com.signaltrail.dto;
import com.signaltrail.entity.*;
import java.time.Instant;
public record AggregatedBubbleResponse(Double latitude, Double longitude, Carrier carrier, SignalStatus signalStatus,
                                       Double averageSignalStrength, Long reportCount, String mostCommonDevice, Instant lastReportedTime) {}
