package com.signaltrail.controller;

import com.signaltrail.dto.*;
import com.signaltrail.entity.Carrier;
import com.signaltrail.service.AnalyticsService;
import com.signaltrail.service.NetworkHeatmapService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AnalyticsController {
  private final AnalyticsService analyticsService;
  private final NetworkHeatmapService networkHeatmapService;

  @Operation(summary = "Get analytics summary", description = "Returns overall report counts, per-carrier counts, average signal strength and dead-zone counts by route.")
  @GetMapping("/analytics/summary")
  public AnalyticsSummaryResponse summary() { return analyticsService.summary(); }

  @Operation(summary = "Get carrier comparison analytics", description = "Compares telecom carriers by total reports, dead-zone ratio, average signal and unique devices.")
  @GetMapping("/analytics/carrier-comparison")
  public List<CarrierComparisonDto> comp() { return analyticsService.carrierComparison(); }

  @Operation(summary = "Get dead-zone density by route", description = "Ranks train routes by dead-zone percentage with severity buckets.")
  @GetMapping("/analytics/route-dead-zones")
  public List<RouteDeadZoneDto> route() { return analyticsService.routeDeadZones(); }

  @Operation(summary = "Legacy next-zone prediction", description = "Backwards-compatible endpoint that maps to route-alerts from nearest route segment.")
  @GetMapping("/predictions/next-zone")
  public PredictionResponse predict(@RequestParam String trainNumber, @RequestParam Carrier carrier, @RequestParam Double lat, @RequestParam Double lng) {
    var snap = networkHeatmapService.nearestSegment(trainNumber, lat, lng, 15.0);
    int currentSegment = snap.segmentIndex() == null ? 0 : snap.segmentIndex();
    RouteAlertsResponseDto alerts = networkHeatmapService.routeAlerts(trainNumber, carrier, currentSegment, null);
    return new PredictionResponse(alerts.message(), alerts.nextDeadZoneDistanceKm(), alerts.nextDeadZoneEtaMinutes(), alerts.currentStatus());
  }
}
