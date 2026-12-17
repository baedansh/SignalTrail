package com.signaltrail.service;

import com.signaltrail.dto.RouteAlertsResponseDto;
import com.signaltrail.dto.RouteHeatmapSegmentDto;
import com.signaltrail.entity.Carrier;
import com.signaltrail.entity.NetworkReport;
import com.signaltrail.repository.NetworkReportRepository;
import com.signaltrail.util.GeoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NetworkHeatmapService {
  private final TrainRouteService trainRouteService;
  private final NetworkReportRepository reportRepository;

  public List<RouteHeatmapSegmentDto> routeHeatmap(String trainNumber, Carrier carrier) {
    var route = trainRouteService.route(trainNumber);
    if (route.size() < 2) return List.of();

    Map<Integer, List<NetworkReport>> bySegment = reportRepository
        .findBySnappedTrainNumberAndCarrierAndOnRouteTrue(trainNumber, carrier)
        .stream()
        .filter(r -> r.getSnappedSegmentIndex() != null)
        .collect(Collectors.groupingBy(NetworkReport::getSnappedSegmentIndex));

    List<RouteHeatmapSegmentDto> segments = new ArrayList<>();
    for (int i = 0; i < route.size() - 1; i++) {
      var from = route.get(i);
      var to = route.get(i + 1);
      var reports = bySegment.getOrDefault(i, List.of());

      String status = "UNKNOWN";
      double avg = -120;
      long count = reports.size();
      double confidence = 0;
      if (!reports.isEmpty()) {
        avg = reports.stream().mapToInt(NetworkReport::getSignalStrengthDbm).average().orElse(-120);
        if (avg >= -90) status = "GOOD";
        else if (avg >= -110) status = "WEAK";
        else status = "NO_NETWORK";
        confidence = Math.min(0.98, count / 12.0);
      }

      segments.add(new RouteHeatmapSegmentDto(
          i,
          from.latitude(), from.longitude(),
          to.latitude(), to.longitude(),
          status,
          round(avg),
          count,
          round(confidence),
          from.distanceFromSourceKm(),
          to.stationName()
      ));
    }
    return segments;
  }

  public RouteAlertsResponseDto routeAlerts(String trainNumber, Carrier carrier, Integer currentSegmentIndex, Double speedKmph) {
    return routeAlerts(trainNumber, carrier, currentSegmentIndex, speedKmph, null);
  }

  public RouteAlertsResponseDto routeAlerts(String trainNumber, Carrier carrier, Integer currentSegmentIndex,
                                             Double speedKmph, Double progressPercent) {
    List<RouteHeatmapSegmentDto> segments = routeHeatmap(trainNumber, carrier);
    if (segments.isEmpty()) {
      return new RouteAlertsResponseDto("UNKNOWN", null, null, null, null, "No route data available");
    }

    int currentIndex = Math.max(0, Math.min(currentSegmentIndex == null ? 0 : currentSegmentIndex, segments.size() - 1));
    RouteHeatmapSegmentDto current = segments.get(currentIndex);
    double speed = speedKmph == null || speedKmph <= 0 ? 55.0 : speedKmph;

    double position = current.distanceFromSourceKm();
    if (progressPercent != null) {
      var points = trainRouteService.route(trainNumber);
      position = GeoUtil.clamp(points.getLast().distanceFromSourceKm() * progressPercent / 100,
          position, points.get(currentIndex + 1).distanceFromSourceKm());
    }
    boolean offline = "NO_NETWORK".equals(current.status());
    RouteHeatmapSegmentDto nextRed = null;
    for (int i = currentIndex + 1; i < segments.size(); i++) {
      if (!offline && "NO_NETWORK".equals(segments.get(i).status())) {
        nextRed = segments.get(i);
        break;
      }
    }

    RouteHeatmapSegmentDto nextGreen = null;
    for (int i = currentIndex + 1; i < segments.size(); i++) {
      if ((offline || (nextRed != null && i > nextRed.segmentIndex())) && "GOOD".equals(segments.get(i).status())) {
        nextGreen = segments.get(i);
        break;
      }
    }

    Double deadDist = nextRed == null ? null : Math.max(0, nextRed.distanceFromSourceKm() - position);
    Integer deadEta = deadDist == null ? null : (int) Math.round((deadDist / speed) * 60);

    Double returnDist = nextGreen == null ? null : Math.max(0, nextGreen.distanceFromSourceKm() - position);
    Integer returnEta = returnDist == null ? null : (int) Math.round(returnDist / speed * 60);

    String message;
    if (deadDist != null && deadEta != null && deadDist > 0) {
      message = "Dead zone expected in " + round(deadDist) + " km / " + deadEta + " min";
    } else if ("NO_NETWORK".equals(current.status()) && returnDist != null) {
      message = "Network likely returns in " + round(returnDist) + " km / " + returnEta + " min";
    } else {
      message = offline ? "No network. Return time unknown." : "No further dead zone reported.";
    }

    return new RouteAlertsResponseDto(current.status(), roundOrNull(deadDist), deadEta, roundOrNull(returnDist), returnEta, message);
  }

  public SnappedSegmentResult nearestSegment(String trainNumber, Double lat, Double lng, double thresholdKm) {
    var route = trainRouteService.route(trainNumber);
    if (route.size() < 2) return new SnappedSegmentResult(null, null, false);

    int bestIndex = -1;
    double bestDistance = Double.MAX_VALUE;
    for (int i = 0; i < route.size() - 1; i++) {
      var p1 = route.get(i);
      var p2 = route.get(i + 1);
      double d = GeoUtil.pointToSegmentDistanceKm(lat, lng, p1.latitude(), p1.longitude(), p2.latitude(), p2.longitude());
      if (d < bestDistance) {
        bestDistance = d;
        bestIndex = i;
      }
    }

    boolean onRoute = bestDistance <= thresholdKm;
    return new SnappedSegmentResult(bestIndex, round(bestDistance), onRoute);
  }

  private double round(double v) { return Math.round(v * 100.0) / 100.0; }
  private Double roundOrNull(Double v) { return v == null ? null : round(v); }

  public record SnappedSegmentResult(Integer segmentIndex, Double distanceKm, boolean onRoute) {}
}
