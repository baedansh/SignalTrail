package com.signaltrail.service.provider;

import com.signaltrail.dto.*;
import com.signaltrail.entity.RoutePoint;
import com.signaltrail.exception.NotFoundException;
import com.signaltrail.repository.RoutePointRepository;
import com.signaltrail.repository.TrainRouteRepository;
import com.signaltrail.util.GeoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DemoTrainDataProvider implements TrainDataProvider {
  private final TrainRouteRepository trainRouteRepository;
  private final RoutePointRepository routePointRepository;

  @Override
  public TrainRouteDto getTrainProfile(String trainNumber) {
    var route = trainRouteRepository.findByTrainNumber(trainNumber).orElseThrow(() -> new NotFoundException("Train not found"));
    return mapRoute(route.getTrainNumber());
  }

  @Override
  public List<RoutePointDto> getRoute(String trainNumber) {
    return routePointRepository.findByTrainRoute_TrainNumberOrderByPointOrderAsc(trainNumber).stream().map(this::toRoutePointDto).toList();
  }

  @Override
  public List<TrainSearchResultDto> search(String query) {
    return trainRouteRepository.findByTrainNumberContainingIgnoreCaseOrTrainNameContainingIgnoreCase(query, query).stream()
        .map(t -> new TrainSearchResultDto(t.getTrainNumber(), t.getTrainName(), t.getSourceStation(), t.getDestinationStation(), t.getTotalDistanceKm(), t.getScheduledDurationMinutes()))
        .toList();
  }

  @Override
  public TrainRunningStatusDto getRunningStatus(String trainNumber, LocalDate journeyDate, Double progressPercentOverride) {
    TrainRouteDto profile = getTrainProfile(trainNumber);
    List<RoutePointDto> points = new ArrayList<>(getRoute(trainNumber));
    if (points.size() < 2) {
      throw new NotFoundException("Route points are not available");
    }

    double progress = progressPercentOverride != null
        ? GeoUtil.clamp(progressPercentOverride, 0, 100)
        : simulateProgress(profile.scheduledDurationMinutes());

    double targetDistance = (profile.totalDistanceKm() == null ? points.get(points.size() - 1).distanceFromSourceKm() : profile.totalDistanceKm()) * (progress / 100.0);

    int currentSegment = 0;
    RoutePointDto from = points.get(0);
    RoutePointDto to = points.get(1);
    for (int i = 0; i < points.size() - 1; i++) {
      RoutePointDto p1 = points.get(i);
      RoutePointDto p2 = points.get(i + 1);
      if (targetDistance >= p1.distanceFromSourceKm() && targetDistance <= p2.distanceFromSourceKm()) {
        currentSegment = i;
        from = p1;
        to = p2;
        break;
      }
    }

    double segDistance = Math.max(0.1, to.distanceFromSourceKm() - from.distanceFromSourceKm());
    double ratio = (targetDistance - from.distanceFromSourceKm()) / segDistance;
    double[] current = GeoUtil.interpolate(from.latitude(), from.longitude(), to.latitude(), to.longitude(), ratio);

    int delay = Math.abs((trainNumber + journeyDate).hashCode() % 35);
    double speed = 58 + Math.abs((trainNumber + "speed").hashCode() % 38);
    int etaToNext = (int) Math.max(1, Math.round((segDistance * (1 - GeoUtil.clamp(ratio, 0, 1)) / speed) * 60));

    String statusText = delay <= 5 ? "On time" : "Running " + delay + " min late";

    return new TrainRunningStatusDto(
        trainNumber,
        journeyDate.toString(),
        current[0],
        current[1],
        currentSegment,
        from.stationName(),
        to.stationName(),
        delay,
        Math.round(speed * 10.0) / 10.0,
        Math.round(progress * 10.0) / 10.0,
        etaToNext,
        statusText
    );
  }

  private double simulateProgress(Integer scheduledDurationMinutes) {
    int duration = scheduledDurationMinutes == null || scheduledDurationMinutes <= 0 ? 1440 : scheduledDurationMinutes;
    long minutesFromStart = ChronoUnit.MINUTES.between(LocalTime.of(6, 0), LocalTime.now());
    return GeoUtil.clamp((minutesFromStart * 100.0) / duration, 0, 100);
  }

  private TrainRouteDto mapRoute(String trainNumber) {
    var route = trainRouteRepository.findByTrainNumber(trainNumber).orElseThrow(() -> new NotFoundException("Train not found"));
    return new TrainRouteDto(
        route.getId(),
        route.getTrainNumber(),
        route.getTrainName(),
        route.getSourceStation(),
        route.getDestinationStation(),
        route.getTotalDistanceKm(),
        route.getScheduledDurationMinutes(),
        route.getPoints().stream().map(this::toRoutePointDto).toList()
    );
  }

  private RoutePointDto toRoutePointDto(RoutePoint p) {
    return new RoutePointDto(
        p.getPointOrder(),
        p.getStationCode(),
        p.getStationName(),
        p.getLatitude(),
        p.getLongitude(),
        p.getDistanceFromSourceKm(),
        p.getScheduledArrival(),
        p.getScheduledDeparture(),
        p.getDayNumber()
    );
  }
}
