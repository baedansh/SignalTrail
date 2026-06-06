package com.signaltrail.service.provider;

import com.signaltrail.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ExternalTrainDataProvider implements TrainDataProvider {
  private final DemoTrainDataProvider demoTrainDataProvider;

  @Value("${app.indian-rail-api-key:}")
  private String apiKey;

  @Override
  public TrainRouteDto getTrainProfile(String trainNumber) {
    return demoTrainDataProvider.getTrainProfile(trainNumber);
  }

  @Override
  public List<RoutePointDto> getRoute(String trainNumber) {
    return demoTrainDataProvider.getRoute(trainNumber);
  }

  @Override
  public List<TrainSearchResultDto> search(String query) {
    return demoTrainDataProvider.search(query);
  }

  @Override
  public TrainRunningStatusDto getRunningStatus(String trainNumber, LocalDate journeyDate, Double progressPercentOverride) {
    TrainRunningStatusDto status = demoTrainDataProvider.getRunningStatus(trainNumber, journeyDate, progressPercentOverride);
    String text = (apiKey == null || apiKey.isBlank())
        ? status.statusText() + " (Demo provider fallback)"
        : status.statusText() + " (External provider integration placeholder)";
    return new TrainRunningStatusDto(
        status.trainNumber(),
        status.journeyDate(),
        status.currentLat(),
        status.currentLng(),
        status.currentSegmentIndex(),
        status.lastStation(),
        status.nextStation(),
        status.delayMinutes(),
        status.speedKmph(),
        status.journeyProgressPercent(),
        status.etaToNextStationMinutes(),
        text
    );
  }
}
