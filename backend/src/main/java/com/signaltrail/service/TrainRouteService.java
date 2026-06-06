package com.signaltrail.service;

import com.signaltrail.dto.*;
import com.signaltrail.entity.RoutePoint;
import com.signaltrail.entity.TrainRoute;
import com.signaltrail.exception.NotFoundException;
import com.signaltrail.repository.TrainRouteRepository;
import com.signaltrail.service.provider.TrainDataProviderSelector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainRouteService {
  private final TrainDataProviderSelector selector;
  private final TrainRouteRepository trainRouteRepository;

  public TrainRouteDto getByTrainNumber(String trainNumber) {
    return selector.activeProvider().getTrainProfile(trainNumber);
  }

  public List<RoutePointDto> route(String trainNumber) {
    return selector.activeProvider().getRoute(trainNumber);
  }

  public List<TrainSearchResultDto> search(String query) {
    return selector.activeProvider().search(query == null ? "" : query);
  }

  public List<TrainSearchResultDto> listAll() {
    return selector.activeProvider().search("");
  }

  public TrainRouteDto createOrUpdate(Long id, TrainRouteDto dto) {
    TrainRoute route = id == null ? new TrainRoute() : trainRouteRepository.findById(id).orElseThrow(() -> new NotFoundException("Train not found"));
    route.setTrainNumber(dto.trainNumber());
    route.setTrainName(dto.trainName());
    route.setSourceStation(dto.sourceStation());
    route.setDestinationStation(dto.destinationStation());
    route.setTotalDistanceKm(dto.totalDistanceKm());
    route.setScheduledDurationMinutes(dto.scheduledDurationMinutes());
    route.getPoints().clear();
    for (RoutePointDto p : dto.points()) {
      route.getPoints().add(RoutePoint.builder()
          .pointOrder(p.pointOrder())
          .stationCode(p.stationCode())
          .stationName(p.stationName())
          .latitude(p.latitude())
          .longitude(p.longitude())
          .distanceFromSourceKm(p.distanceFromSourceKm())
          .scheduledArrival(p.scheduledArrival())
          .scheduledDeparture(p.scheduledDeparture())
          .dayNumber(p.dayNumber())
          .trainRoute(route)
          .build());
    }
    TrainRoute saved = trainRouteRepository.save(route);
    return selector.activeProvider().getTrainProfile(saved.getTrainNumber());
  }

  public void delete(Long id) {
    trainRouteRepository.deleteById(id);
  }
}
