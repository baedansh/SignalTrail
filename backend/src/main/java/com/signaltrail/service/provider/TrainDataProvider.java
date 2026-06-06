package com.signaltrail.service.provider;

import com.signaltrail.dto.*;

import java.time.LocalDate;
import java.util.List;

public interface TrainDataProvider {
  TrainRouteDto getTrainProfile(String trainNumber);
  List<RoutePointDto> getRoute(String trainNumber);
  List<TrainSearchResultDto> search(String query);
  TrainRunningStatusDto getRunningStatus(String trainNumber, LocalDate journeyDate, Double progressPercentOverride);
}
