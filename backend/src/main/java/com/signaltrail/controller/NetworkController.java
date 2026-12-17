package com.signaltrail.controller;

import com.signaltrail.dto.RouteAlertsResponseDto;
import com.signaltrail.dto.RouteHeatmapSegmentDto;
import com.signaltrail.entity.Carrier;
import com.signaltrail.service.NetworkHeatmapService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NetworkController {
  private final NetworkHeatmapService networkHeatmapService;

  @Operation(summary = "Get route heatmap", description = "Returns color-coded network segments aligned directly on the train route.")
  @GetMapping("/network/route-heatmap")
  public List<RouteHeatmapSegmentDto> routeHeatmap(@RequestParam String trainNumber, @RequestParam Carrier carrier) {
    return networkHeatmapService.routeHeatmap(trainNumber, carrier);
  }

  @Operation(summary = "Get route-based network alerts", description = "Predicts next dead-zone and likely network return using current segment index.")
  @GetMapping("/predictions/route-alerts")
  public RouteAlertsResponseDto routeAlerts(
      @RequestParam String trainNumber,
      @RequestParam Carrier carrier,
      @RequestParam Integer currentSegmentIndex,
      @RequestParam(required = false) Double speedKmph,
      @RequestParam(required = false) Double progressPercent
  ) {
    return networkHeatmapService.routeAlerts(trainNumber, carrier, currentSegmentIndex, speedKmph, progressPercent);
  }
}
